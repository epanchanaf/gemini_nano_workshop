(() => {
  const steps = [...document.querySelectorAll('.course > section')];
  const index = document.querySelector('.toc ol');
  const picker = document.querySelector('.mobile-index select');
  const checks = [...document.querySelectorAll('[data-complete]')];
  const labs = [...document.querySelectorAll('.practice')];
  const storageKey = 'gemini-nano-codelab-v1.1';
  const completed = new Set();

  // Los identificadores siguen siendo válidos aunque cambie el orden de las lecciones.
  try {
    const saved = JSON.parse(localStorage.getItem(storageKey));
    if (Array.isArray(saved)) saved.forEach(id => completed.add(id));
  } catch {
    // Algunos navegadores restringen el almacenamiento al abrir un archivo local.
  }

  function renderProgress() {
    checks.forEach(box => { box.checked = completed.has(box.dataset.complete); });
    const count = labs.filter(lab => completed.has(lab.id)).length;
    document.querySelectorAll('[data-count]').forEach(label => {
      label.textContent = count + ' de ' + labs.length + ' prácticas verificadas';
    });
    const meter = document.querySelector('.score progress');
    meter.max = labs.length;
    meter.value = count;
  }

  checks.forEach(box => box.addEventListener('change', () => {
    const id = box.dataset.complete;
    if (box.checked) completed.add(id);
    else completed.delete(id);
    renderProgress();
    try {
      localStorage.setItem(storageKey, JSON.stringify([...completed]));
    } catch {
      // La lista sigue funcionando durante la sesión.
    }
  }));
  renderProgress();

  function linkTo(step, label, className) {
    const link = document.createElement('a');
    link.href = '#' + step.id;
    link.textContent = label;
    link.className = className;
    return link;
  }

  // El índice, los números y ambos botones derivan del mismo orden del HTML.
  const links = steps.map((step, i) => {
    const number = i + 1;
    const title = number + '. ' + step.dataset.title;
    const entry = linkTo(step, title, 'lesson');
    const item = document.createElement('li');
    item.append(entry);
    index.append(item);
    picker.add(new Option(title, step.id));
    step.dataset.step = number;
    if (i > 0) {
      step.querySelector('.number').textContent = number + '.';
      const nav = document.createElement('nav');
      nav.className = 'nav';
      nav.setAttribute('aria-label', 'Navegación entre pasos');
      const next = steps[i + 1];
      nav.append(linkTo(steps[i - 1], '← Anterior', 'back'),
        next ? linkTo(next, 'Siguiente · ' + next.dataset.title + ' →', 'next')
             : linkTo(steps[0], 'Volver al inicio ↑', 'next'));
      step.append(nav);
    }
    return entry;
  });

  function showStep() {
    const target = document.getElementById(location.hash.slice(1));
    const step = target?.closest('.course > section') || steps[0];
    const i = steps.indexOf(step);
    steps.forEach(section => { section.hidden = section !== step; });
    links.forEach((link, n) => {
      link.classList.toggle('active', i === n);
      if (i === n) link.setAttribute('aria-current', 'step');
      else link.removeAttribute('aria-current');
    });
    picker.value = step.id;
    document.querySelector('#progress').style.width = (100 * i / (steps.length - 1)) + '%';
    const heading = target?.matches('.practice') ? target.querySelector('h3') : step.querySelector('h1, h2');
    if (location.hash) {
      heading.tabIndex = -1;
      heading.focus({ preventScroll: true });
    }
    if (target?.matches('.practice')) target.scrollIntoView({ block: 'start' });
    else window.scrollTo(0, 0);
    if (index.offsetHeight) {
      const sidebar = index.parentElement;
      const current = links[i];
      if (current.offsetTop < sidebar.scrollTop ||
          current.offsetTop + current.offsetHeight > sidebar.scrollTop + sidebar.clientHeight) {
        sidebar.scrollTop = current.offsetTop - sidebar.clientHeight / 2;
      }
    }
  }

  picker.addEventListener('change', () => { location.hash = picker.value; });
  window.addEventListener('hashchange', showStep);

  // Resalta solo el texto del ejemplo sin interpretar Kotlin como HTML.
  const token = /(?<comment>\/\/[^\n]*|\/\*[\s\S]*?\*\/)|(?<string>"(?:\\.|[^"\\])*")|(?<annotation>@\w+)|(?<keyword>\b(?:abstract|as|class|data|else|false|fun|if|in|interface|internal|is|null|object|override|private|return|suspend|throw|true|try|val|var|when|while|catch|finally)\b)|(?<type>\b[A-Z]\w*)|(?<number>\b\d[\d_]*\b)/g;
  for (const block of document.querySelectorAll('pre[data-language="kotlin"] code')) {
    const source = block.textContent;
    const fragment = document.createDocumentFragment();
    let start = 0;
    for (const match of source.matchAll(token)) {
      const span = document.createElement('span');
      span.className = Object.keys(match.groups).find(key => match.groups[key] !== undefined);
      span.textContent = match[0];
      fragment.append(source.slice(start, match.index), span);
      start = match.index + match[0].length;
    }
    fragment.append(source.slice(start));
    block.replaceChildren(fragment);
  }
  showStep();
})();
