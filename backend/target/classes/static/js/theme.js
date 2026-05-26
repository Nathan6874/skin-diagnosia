/**
 * Gestion du thème clair / sombre — partagé sur tout le site
 */
(function (global) {
  const STORAGE_KEY = 'skin-diagnosia-theme';

  function preferredTheme() {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved === 'light' || saved === 'dark') return saved;
    return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem(STORAGE_KEY, theme);
    document.querySelectorAll('.theme-toggle-label').forEach((el) => {
      el.textContent = theme === 'dark' ? 'Mode clair' : 'Mode sombre';
    });
    document.querySelectorAll('.theme-toggle').forEach((btn) => {
      btn.setAttribute('aria-label', theme === 'dark' ? 'Passer en mode clair' : 'Passer en mode sombre');
      btn.setAttribute('title', theme === 'dark' ? 'Mode clair' : 'Mode sombre');
    });
  }

  function getTheme() {
    return document.documentElement.getAttribute('data-theme') || 'light';
  }

  function toggleTheme() {
    applyTheme(getTheme() === 'dark' ? 'light' : 'dark');
  }

  function initThemeToggles() {
    document.querySelectorAll('[data-theme-toggle]').forEach((btn) => {
      btn.addEventListener('click', toggleTheme);
    });
  }

  /* Appliqué avant le rendu (script inline dans le head) */
  global.SkinTheme = {
    STORAGE_KEY,
    preferredTheme,
    applyTheme,
    getTheme,
    toggleTheme,
    initThemeToggles,
  };

  function init() {
    applyTheme(getTheme());
    initThemeToggles();
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})(window);
