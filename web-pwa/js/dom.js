/**
 * Safe DOM helpers — builds nodes with textContent only (prevents XSS / innerHTML injection).
 */
export function el(tag, attrs = {}, ...children) {
  const node = document.createElement(tag);
  if (attrs && typeof attrs === 'object') {
    for (const [key, value] of Object.entries(attrs)) {
      if (value === null || value === undefined || value === false) continue;
      if (key === 'className') {
        node.className = value;
      } else if (key === 'dataset' && typeof value === 'object') {
        for (const [dk, dv] of Object.entries(value)) {
          node.dataset[dk] = String(dv);
        }
      } else if (key.startsWith('on') && typeof value === 'function') {
        node.addEventListener(key.slice(2).toLowerCase(), value);
      } else if (key === 'value' || key === 'checked' || key === 'disabled' || key === 'selected' || key === 'required') {
        node[key] = value;
      } else {
        node.setAttribute(key, String(value));
      }
    }
  }
  appendChildren(node, children);
  return node;
}

function appendChildren(parent, children) {
  for (const child of children) {
    if (child === null || child === undefined || child === false) continue;
    if (Array.isArray(child)) {
      appendChildren(parent, child);
    } else if (child instanceof Node) {
      parent.appendChild(child);
    } else {
      parent.appendChild(document.createTextNode(String(child)));
    }
  }
}

export function clear(node) {
  while (node.firstChild) {
    node.removeChild(node.firstChild);
  }
}

export function safeUrl(raw) {
  if (!raw || typeof raw !== 'string') return null;
  const trimmed = raw.trim();
  try {
    const parsed = new URL(trimmed);
    if (parsed.protocol === 'https:' || parsed.protocol === 'http:') {
      return parsed.href;
    }
    return null;
  } catch {
    return null;
  }
}

export function fmtInr(amount) {
  const num = Number(amount || 0);
  try {
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(num);
  } catch {
    return `₹${num}`;
  }
}

export function fmtDate(timestamp) {
  if (!timestamp) return '';
  try {
    const d = typeof timestamp.toDate === 'function' ? timestamp.toDate() : new Date(timestamp);
    return d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
  } catch {
    return '';
  }
}

export function showToast(message) {
  const root = document.getElementById('toast-root');
  if (!root || !message) return;
  const item = el('div', { className: 'toast' }, message);
  root.appendChild(item);
  setTimeout(() => {
    item.remove();
  }, 3400);
}

export function openModal(title, contentNodes, onClose) {
  const root = document.getElementById('modal-root');
  if (!root) return;
  clear(root);

  const close = () => {
    root.classList.add('hidden');
    clear(root);
    if (onClose) onClose();
  };

  const sheet = el('div', { className: 'modal-sheet', onClick: (e) => e.stopPropagation() },
    el('div', { className: 'row-between' },
      el('h3', { className: 'display-title', style: 'font-size:19px; color:#FFFFFF;' }, title),
      el('button', { className: 'icon-btn', type: 'button', 'aria-label': 'Close dialog', onClick: close }, '✕'),
    ),
    ...(Array.isArray(contentNodes) ? contentNodes : [contentNodes]),
  );

  root.onclick = close;
  root.appendChild(sheet);
  root.classList.remove('hidden');
  return close;
}

export function closeModal() {
  const root = document.getElementById('modal-root');
  if (!root) return;
  root.classList.add('hidden');
  clear(root);
}
