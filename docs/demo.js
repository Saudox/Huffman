// Use the Java decoder's big-endian header and preorder tree format.
function encode(bytes, n) {
  const size = Math.floor(bytes.length / n);
  const tail = bytes.subarray(size * n);
  const frequencies = new Map();
  const blocks = [];
  for (let i = 0; i < size; i++) {
    const block = bytes.subarray(i * n, i * n + n);
    const key = block.join(",");
    if (!frequencies.has(key)) frequencies.set(key, {block, count: 0});
    const leaf = frequencies.get(key);
    leaf.count++;
    blocks.push(leaf);
  }

  // Merge the two smallest weights using two sorted queues.
  const leaves = Array.from(frequencies.values()).sort((a, b) => a.count - b.count);
  const parents = [];
  let nextLeaf = 0, nextParent = 0;
  function take() {
    if (nextParent === parents.length ||
        (nextLeaf < leaves.length && leaves[nextLeaf].count <= parents[nextParent].count)) {
      return leaves[nextLeaf++];
    }
    return parents[nextParent++];
  }
  while (leaves.length - nextLeaf + parents.length - nextParent > 1) {
    const left = take(), right = take();
    parents.push({left, right, count: left.count + right.count});
  }
  const tree = [];
  function visit(node, code) {
    if (node.block) {
      tree.push(1, ...node.block);
      node.code = code || "0";
    } else {
      tree.push(0);
      visit(node.left, code + "0");
      visit(node.right, code + "1");
    }
  }
  if (size) visit(take(), "");

  const bitCount = leaves.reduce((sum, leaf) => sum + leaf.count * leaf.code.length, 0);
  const payload = Math.ceil(bitCount / 8);
  const header = 16 + tree.length;
  const archive = new Uint8Array(header + payload + tail.length);
  const view = new DataView(archive.buffer);
  view.setUint32(0, n);
  view.setBigUint64(4, BigInt(size));
  view.setUint32(12, tail.length);
  archive.set(tree, 16);
  let bit = 0;
  for (const leaf of blocks) {
    for (const digit of leaf.code) {
      if (digit === "1") archive[header + (bit >> 3)] |= 128 >> (bit % 8);
      bit++;
    }
  }
  archive.set(tail, header + payload);
  return {archive, leaves: leaves.reverse(), parts: [header, payload, tail.length]};
}

const input = document.querySelector("#text");
const save = document.querySelector("#save");
const sizes = document.querySelectorAll("[data-n]");
let n = 1;
function update() {
  for (const button of sizes) button.setAttribute("aria-pressed", button.dataset.n == n);
  const bytes = new TextEncoder().encode(input.value);
  const {archive, leaves, parts} = encode(bytes, n);
  if (save.href) URL.revokeObjectURL(save.href);
  save.href = URL.createObjectURL(new Blob([archive], {type: "application/octet-stream"}));
  document.querySelector("#summary").textContent = bytes.length + " bytes → " + archive.length + " bytes";
  const diff = bytes.length - archive.length;
  document.querySelector("#note").textContent = diff > 0
    ? "Saved " + diff + " bytes including the tree and header."
    : diff === 0 ? "The archive and input have the same size."
    : "The archive grew by " + (-diff) + " bytes. Even an empty message needs a 16-byte header.";
  document.querySelector("#key").replaceChildren();
  document.querySelectorAll(".strip i").forEach((bar, i) => {
    const color = ["#ffcf3f", "#6fddac", "#85bfff"][i];
    bar.style.width = parts[i] / archive.length * 100 + "%";
    bar.style.background = color;
    const label = document.createElement("span");
    label.style.setProperty("--color", color);
    label.textContent = ["Header + tree", "Encoded data", "Trailing bytes"][i] + " · " + parts[i] + " B";
    document.querySelector("#key").append(label);
  });
  const table = document.querySelector("tbody");
  table.replaceChildren();
  document.querySelector("#count").textContent = (leaves.length > 32 ? "Top 32 of " : "") + leaves.length + " blocks";
  for (const leaf of leaves.slice(0, 32)) {
    const row = table.insertRow();
    row.insertCell().textContent = Array.from(leaf.block, b => b.toString(16).padStart(2, "0")).join(" ");
    row.insertCell().textContent = leaf.count;
    row.insertCell().textContent = leaf.code;
  }
}
for (const button of sizes) button.onclick = () => { n = Number(button.dataset.n); update(); };
input.oninput = update;
document.querySelector("#short").onclick = () => { input.value = "BANANA"; update(); };
document.querySelector("#repeat").onclick = () => { input.value = "BANANA BANDANA ".repeat(8); update(); };
document.querySelector("#repeat").click();
