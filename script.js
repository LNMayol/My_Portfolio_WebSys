/* ============ FOOTER YEAR ============ */
document.querySelectorAll('#year').forEach(el => {
  el.textContent = new Date().getFullYear();
});

/* ============ ACTIVE NAV LINK ============ */
(() => {
  const path = location.pathname.split('/').pop() || 'index.html';
  document.querySelectorAll('.nav-links a').forEach(a => {
    if (a.getAttribute('href') === path) a.classList.add('active');
  });
})();

/* ============ PROJECT DATA ============ */
const PROJECTS = [
  {
    id: 'book-manager',
    title: 'Book Manager',
    fruit: '🍎',
    tags: ['Java', 'Swing', 'Tree', 'Hash Table', 'Graph'],
    desc: 'A Java desktop library management system with book categories, ISBN lookup, recommendations, and graph traversal.',
    preview: 'images/book-manager.png',
    demo: 'projects-apps/book-manager/index.html',
    repo: 'projects-apps/book-manager/BookManager.java'
  },
  {
    id: 'campus-nav',
    title: 'Campus Navigation System',
    fruit: '🍋',
    tags: ['HTML', 'CSS', 'JavaScript', 'BFS'],
    desc: 'Finds the shortest route between campus buildings using a graph and breadth-first search. Pick a start and destination to see step-by-step directions.',
    preview: 'images/campus-nav.png',
    demo: 'projects-apps/campus-navigation/index.html',
    repo: 'https://github.com/LNMayol/My_Portfolio_WebSys/tree/main/projects-apps/campus-navigation'
  },
  {
    id: 'cashier-app',
    title: 'Store Cashier App',
    fruit: '🍊',
    tags: ['HTML', 'CSS', 'JavaScript'],
    desc: 'A point-of-sale web app for small stores. Add items to a cart, compute totals, enter cash, and get change with a printable receipt view.',
    preview: 'images/cashier-app.png',
    demo: 'projects-apps/cashier-app/index.html',
    repo: 'https://github.com/LNMayol/My_Portfolio_WebSys/tree/main/projects-apps/cashier-app'
  },
  {
    id: 'smart-inventory',
    title: 'Smart Inventory System',
    fruit: '🍐',
    tags: ['HTML', 'CSS', 'JavaScript', 'localStorage'],
    desc: 'Tracks stock for small stores — add products, update quantities, search, and get low-stock alerts. Data persists in localStorage.',
    preview: 'images/inventory-system.png',
    demo: 'projects-apps/inventory-system/index.html',
    repo: 'https://github.com/LNMayol/My_Portfolio_WebSys/tree/main/projects-apps/smart-inventory'
  },
  {
    id: 'enrollment-system',
    title: 'Enrollment System',
    fruit: '🍇',
    tags: ['HTML', 'CSS', 'JavaScript', 'localStorage'],
    desc: 'A browser enrollment tool: add students, enroll them in courses, view records, and remove enrollments. Saves data in localStorage.',
    preview: 'images/enrollment-system.png',
    demo: 'projects-apps/enrollment-system/index.html',
    repo: 'https://github.com/LNMayol/My_Portfolio_WebSys/tree/main/projects-apps/enrollment-system'
  }
];

/* ============ CLOUD SCROLL EFFECT ============ */
(() => {
  const hero = document.querySelector('.hero-sky');
  if (!hero) return;

  const update = () => {
    const rect = hero.getBoundingClientRect();
    // when we've scrolled at least 25% of the hero height
    const threshold = rect.height * 0.25;
    document.body.classList.toggle('cloudy', -rect.top > threshold);
  };

  window.addEventListener('scroll', update, { passive: true });
  window.addEventListener('resize', update);
  update();
})();

/* ============ PROJECT GRID (fallback + projects page) ============ */
(() => {
  const grid = document.querySelector('#project-grid');
  if (!grid) return;

  PROJECTS.forEach(p => {
    const card = document.createElement('div');
    card.className = 'project-card';
    card.innerHTML = `
      ${p.preview
        ? `<img class="project-thumb" src="${p.preview}" alt="${p.title} preview">`
        : `<div class="project-thumb" style="display:grid;place-items:center;color:#6b5a45;font-family:var(--font-display)">${p.fruit} preview coming soon</div>`}
      <h3>${p.title}</h3>
      <p>${p.desc}</p>
      <p class="tools">${p.tags.join(' · ')}</p>
      <button class="btn" type="button">View this project</button>
    `;
    card.querySelector('button').addEventListener('click', () => openProjectModal(p));
    grid.appendChild(card);
  });
})();

/* ============ MODAL ============ */
function openProjectModal(p) {
  closeModal();
  const overlay = document.createElement('div');
  overlay.className = 'modal-overlay';
  overlay.innerHTML = `
    <div class="modal-card" role="dialog" aria-modal="true" aria-label="${p.title}">
      <h3>${p.fruit} ${p.title}</h3>
      <div class="modal-tags">
        ${p.tags.map(t => `<span class="tag">${t}</span>`).join('')}
      </div>
      ${p.preview
        ? `<img class="modal-preview" src="${p.preview}" alt="${p.title} preview">`
        : `<div class="modal-preview" style="display:grid;place-items:center;color:#6b5a45;font-family:var(--font-display)">Preview image coming soon</div>`}
      <p>${p.desc}</p>
      <div class="modal-actions">
        <a class="btn" href="${p.demo}" target="_blank" rel="noopener">${p.id === 'book-manager' ? 'View Project' : 'Try Me!'}</a>
        <a class="btn secondary" href="${p.repo}" target="_blank" rel="noopener">${p.id === 'book-manager' ? 'Java Source' : 'View Details'}</a>
      </div>
    </div>`;
  overlay.addEventListener('click', e => { if (e.target === overlay) closeModal(); });
  document.addEventListener('keydown', escClose);
  document.body.appendChild(overlay);
}
function closeModal() {
  document.querySelectorAll('.modal-overlay').forEach(m => m.remove());
  document.removeEventListener('keydown', escClose);
}
function escClose(e) { if (e.key === 'Escape') closeModal(); }

/* ============ CONTACT FORM ============ */
(() => {
  const form = document.querySelector('#contact-form');
  if (!form) return;
  form.addEventListener('submit', e => {
    e.preventDefault();
    const name = form.querySelector('#name').value.trim();
    const email = form.querySelector('#email').value.trim();
    const message = form.querySelector('#message').value.trim();
    const out = document.querySelector('#form-message');
    if (!name || !email || !message) { out.textContent = 'Please fill in all fields.'; return; }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) { out.textContent = 'Please enter a valid email address.'; return; }
    out.textContent = `Thanks, ${name}! Your message has been noted.`;
    form.reset();
  });
})();
/* Stagger project cards as the meadow enters view. */
(() => {
  const grid = document.querySelector('#project-grid');
  if (!grid) return;
  grid.querySelectorAll('.project-card').forEach((card, i) => {
    card.style.setProperty('--delay', `${i * 90}ms`);
  });
  if ('IntersectionObserver' in window && !matchMedia('(prefers-reduced-motion: reduce)').matches) {
    const observer = new IntersectionObserver(entries => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          document.body.classList.add('nature-ready');
          observer.disconnect();
        }
      });
    }, { threshold: 0.08 });
    observer.observe(grid);
  }
})();
