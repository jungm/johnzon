/*
  Licensed to the Apache Software Foundation (ASF) under one
  or more contributor license agreements.  See the NOTICE file
  distributed with this work for additional information
  regarding copyright ownership.  The ASF licenses this file
  to you under the Apache License, Version 2.0 (the
  "License"); you may not use this file except in compliance
  with the License.  You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing,
  software distributed under the License is distributed on an
  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
  KIND, either express or implied.  See the License for the
  specific language governing permissions and limitations
  under the License.
*/
/* Highlight code locally. Keep a span per line for field matching and line numbers. */
for (const code of document.querySelectorAll('pre code')) {
  const language = code.className.replace('language-', '');
  const grammar = window.Prism?.languages[language];
  const text = code.textContent.trimEnd();
  if (code.closest('.panes, .examples')) {
    code.replaceChildren();
    for (const [index, line] of text.split('\n').entries()) {
      if (index) code.append('\n');
      const span = document.createElement('span');
      span.className = 'line';
      if (grammar) span.innerHTML = Prism.highlight(line, grammar, language);
      else span.textContent = line;
      code.append(span);
    }
  } else if (grammar) {
    code.innerHTML = Prism.highlight(text, grammar, language);
  }
}

document.querySelectorAll('.copy-btn').forEach(button => {
  const label = button.querySelector('span');
  const original = label.textContent;
  let timeout;
  button.addEventListener('click', async () => {
    const source = button.closest('.artifact-line, .codebox, .examples, .sample');
    const active = source.querySelector('[data-api]:not([hidden]), [data-options]:not([hidden])');
    const code = (active || source).querySelector('code');
    clearTimeout(timeout);
    try {
      await navigator.clipboard.writeText(button.dataset.copy || code.textContent.trimEnd());
      label.textContent = 'Copied';
      button.classList.add('done');
    } catch {
      // Keep the full Maven snippet available even when clipboard access is blocked.
      if (button.dataset.copy) code.textContent = button.dataset.copy;
      window.getSelection().selectAllChildren(code);
      label.textContent = 'Selected';
    }
    timeout = setTimeout(() => {
      label.textContent = original;
      button.classList.remove('done');
    }, 2000);
  });
});

const binding = document.querySelector('.binding');
if (binding) {
  const snake = binding.querySelector('[name="snake"]');
  const nulls = binding.querySelector('[name="nulls"]');
  const toggle = binding.querySelector('.source-toggle');
  const source = document.getElementById('full-source');

  function updateBinding() {
    const selection = `${snake.checked}-${nulls.checked}`;
    binding.querySelectorAll('[data-options]').forEach(example => {
      example.hidden = example.dataset.options !== selection;
    });
  }
  // Hover either side to trace a field through the naming strategy.
  const lines = binding.querySelectorAll('.panes .line');
  for (const line of lines) {
    const field = line.textContent.match(/\b(author|release_?year|subtitle|title)\b/i);
    if (!field) continue;
    line.dataset.field = field[0].toLowerCase().replace('_', '');
    line.addEventListener('pointerenter', () => {
      for (const other of lines) {
        other.classList.toggle('paired', other.dataset.field === line.dataset.field);
      }
    });
    line.addEventListener('pointerleave', () => {
      for (const other of lines) other.classList.remove('paired');
    });
  }
  binding.querySelector('.full-source a').addEventListener('click', () => {
    const install = document.getElementById('quickstart');
    install.querySelector('[value="jsonb"]').click();
    if (install.querySelector('[data-format="java"][aria-pressed="true"]')) {
      install.querySelector('[data-format="xml"]').click();
    }
  });
  binding.addEventListener('change', updateBinding);
  updateBinding();
  toggle.addEventListener('click', () => {
    source.hidden = !source.hidden;
    toggle.setAttribute('aria-expanded', String(!source.hidden));
    toggle.querySelector('span').textContent = source.hidden ? 'View full example' : 'Hide full example';
    if (!source.hidden && source.getBoundingClientRect().top > window.innerHeight - 140) {
      toggle.scrollIntoView({block: 'center'});
    }
  });
}

document.querySelectorAll('.setup').forEach(setup => {
  const formats = setup.querySelectorAll('[data-format]');
  function update(format) {
    const api = setup.querySelector('input:checked').value;
    formats.forEach(button => button.setAttribute('aria-pressed', button.dataset.format === format));
    setup.querySelectorAll('[data-api]').forEach(panel => {
      panel.hidden = panel.dataset.api !== api || panel.dataset.language !== format;
    });
  }
  formats.forEach(button => button.addEventListener('click', () => update(button.dataset.format)));
  function refresh() {
    update(setup.querySelector('[aria-pressed=true]').dataset.format);
  }
  setup.addEventListener('change', refresh);
  refresh();
});

document.querySelectorAll('.nav-toggle, .docs-toggle').forEach(toggle => {
  const open = () => toggle.getAttribute('aria-expanded') === 'true';
  const nav = toggle.closest('nav');
  toggle.addEventListener('click', () => toggle.setAttribute('aria-expanded', !open()));
  nav.addEventListener('click', event => {
    if (event.target.closest('a') && open()) toggle.setAttribute('aria-expanded', 'false');
  });
  nav.addEventListener('keydown', event => {
    if (event.key === 'Escape' && open()) {
      toggle.setAttribute('aria-expanded', 'false');
      toggle.focus();
    }
  });
  document.addEventListener('click', event => {
    if (open() && !nav.contains(event.target)) toggle.setAttribute('aria-expanded', 'false');
  });
});

// Search the current release locally. Page titles also work if the index is unavailable.
const dialog = document.querySelector('.search-dialog');
const query = dialog.querySelector('input');
const results = dialog.querySelector('.results');
const pages = Array.from(results.querySelectorAll('a'), link => ({
  url: link.href,
  title: link.querySelector('strong').textContent,
  text: link.querySelector('span').textContent
}));
let sections;

function renderResults() {
  const term = query.value.trim().toLowerCase();
  const matches = [];
  for (const entry of (term && sections) || pages) {
    const title = entry.title.toLowerCase();
    const offset = entry.text.toLowerCase().indexOf(term);
    if (!title.includes(term) && offset < 0) continue;
    const rank = title === term ? 0 : title.startsWith(term) ? 1 : title.includes(term) ? 2 : 3;
    matches.push({entry, offset, rank});
  }

  results.replaceChildren();
  results.scrollTop = 0;
  if (!matches.length) {
    const message = document.createElement('p');
    message.textContent = 'No matches. Try an API name or property.';
    results.append(message);
    return;
  }
  matches.sort((a, b) => a.rank - b.rank);
  for (const {entry, offset} of matches) {
    const link = document.createElement('a');
    link.href = entry.url;
    const title = document.createElement('strong');
    title.textContent = entry.title;
    link.append(title);
    if (term && offset >= 0) {
      const start = offset > 35 ? entry.text.lastIndexOf(' ', offset - 20) + 1 : 0;
      const match = document.createElement('mark');
      const end = offset + term.length;
      match.textContent = entry.text.slice(offset, end);
      link.append((start ? '… ' : '') + entry.text.slice(start, offset), match,
        entry.text.slice(end, end + 80) + (entry.text.length > end + 80 ? '…' : ''));
    } else {
      link.append(entry.text.slice(0, 115).trim() + (entry.text.length > 115 ? '…' : ''));
    }
    results.append(link);
  }
}

async function openSearch() {
  query.value = '';
  renderResults();
  dialog.showModal();
  if (sections) return;
  try {
    const response = await fetch(dialog.dataset.index);
    if (!response.ok) return;
    sections = await response.json();
    if (query.value) renderResults();
  } catch {
    // The page links above are part of the static HTML.
  }
}

document.querySelector('.search-open').addEventListener('click', openSearch);
query.addEventListener('input', renderResults);
dialog.querySelector('button').addEventListener('click', () => dialog.close());
dialog.addEventListener('click', event => {
  if (event.target === dialog || event.target.closest('a')) dialog.close();
});
dialog.addEventListener('keydown', event => {
  if (event.key === 'Escape') {
    event.preventDefault();
    dialog.close();
    return;
  }
  if (event.target === query && event.key === 'Enter') {
    results.querySelector('a')?.click();
  }
  if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
    event.preventDefault();
    if (event.target === query) {
      results.querySelector('a')?.focus();
    } else if (event.key === 'ArrowDown') {
      event.target.nextElementSibling?.focus();
    } else {
      (event.target.previousElementSibling || query).focus();
    }
  }
});
document.addEventListener('keydown', event => {
  if (dialog.open || event.altKey || event.ctrlKey || event.metaKey || event.key !== '/') return;
  if (event.target.matches('input, textarea, [contenteditable]')) return;
  event.preventDefault();
  openSearch();
});

// Indicate the section currently at the top of a guide.
const sectionLinks = Array.from(document.querySelectorAll('.section-links a, .chapter-nav a[href^="#"]'));
if (sectionLinks.length) {
  const headings = sectionLinks.map(link => document.getElementById(decodeURIComponent(link.hash.slice(1))));
  let current;
  function trackHeading() {
    const index = headings.findLastIndex(heading => heading && heading.getBoundingClientRect().top <= 110);
    if (current === sectionLinks[index]) return;
    current?.removeAttribute('aria-current');
    current = sectionLinks[index];
    current?.setAttribute('aria-current', 'location');
  }
  window.addEventListener('scroll', trackHeading, {passive: true});
  trackHeading();
}
