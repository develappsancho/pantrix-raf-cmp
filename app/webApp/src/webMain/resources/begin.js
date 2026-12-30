/*
 * What the page says and shows before the app is there. The app's own words are Kotlin, and come with it.
 */
(function () {
  const words = {
    en: {
      loading: 'Setting the shelf',
      old: 'This browser cannot open Raf',
      oldWords: 'Update your browser, or try Raf on your phone. The app is on Android and iPhone too.'
    },
    tr: {
      loading: 'Raf diziliyor',
      old: 'Bu tarayıcı Raf’ı açamıyor',
      oldWords: 'Tarayıcını güncelle ya da Raf’ı telefonunda dene. Uygulama Android ve iPhone’da da var.'
    },
    ar: {
      loading: 'جارٍ ترتيب الرف',
      old: 'لا يستطيع هذا المتصفح فتح راف',
      oldWords: 'حدّث متصفحك أو جرّب راف على هاتفك. التطبيق متوفر أيضًا على أندرويد وآيفون.'
    }
  };
  // What was set in the app the last time, which its own code keeps under these names.
  function kept(name) {
    try {
      return localStorage.getItem(name);
    } catch (ignored) {
      return null;
    }
  }
  const look = kept('raf.appearance');
  if (look === 'light' || look === 'dark') {
    document.documentElement.dataset.look = look;
    document.documentElement.style.colorScheme = look;
  }

  const asked = (kept('raf.language') || navigator.language).split('-')[0].toLowerCase();
  const language = words[asked] ? asked : 'en';
  document.documentElement.lang = language;
  document.documentElement.dir = language === 'ar' ? 'rtl' : 'ltr';
  document.querySelectorAll('[data-words]').forEach(function (place) {
    place.textContent = words[language][place.dataset.words];
  });

  // Skia is WebAssembly in both of the app's builds, and draws through WebGL.
  function canDraw() {
    try {
      return typeof WebAssembly === 'object' && !!document.createElement('canvas').getContext('webgl2');
    } catch (ignored) {
      return false;
    }
  }

  function giveUp() {
    const loading = document.getElementById('loading');
    // Once the app is drawn, a failure of its own is not the browser's.
    if (!loading) return;
    loading.remove();
    document.getElementById('old').hidden = false;
  }

  if (!canDraw()) giveUp();
  // What the browser cannot compile fails as it is read.
  function isTheBrowsers(failure) {
    return failure instanceof SyntaxError || (typeof WebAssembly === 'object' && failure instanceof WebAssembly.CompileError);
  }
  window.addEventListener('error', function (event) { if (isTheBrowsers(event.error)) giveUp(); });
  window.addEventListener('unhandledrejection', function (event) { if (isTheBrowsers(event.reason)) giveUp(); });
})();
