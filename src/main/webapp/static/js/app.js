(() => {
  'use strict';
  const body = document.body;
  const ctx = body.dataset.contextPath || '';
  const csrfMeta = document.querySelector('meta[name="csrf-token"]');
  const csrf = () => csrfMeta ? csrfMeta.content : '';

  function toast(message, type = 'success') {
    let stack = document.getElementById('toastStack');
    if (!stack) { stack = document.createElement('div'); stack.id = 'toastStack'; stack.className = 'toast-container position-fixed top-0 end-0 p-3'; body.appendChild(stack); }
    const el = document.createElement('div');
    el.className = `toast align-items-center text-bg-${type} border-0`;
    el.setAttribute('role', 'alert');
    const wrapper = document.createElement('div'); wrapper.className = 'd-flex';
    const text = document.createElement('div'); text.className = 'toast-body'; text.textContent = message;
    const close = document.createElement('button'); close.type = 'button'; close.className = 'btn-close btn-close-white me-2 m-auto'; close.dataset.bsDismiss = 'toast';
    wrapper.append(text, close); el.append(wrapper); stack.append(el);
    if (window.bootstrap) { const t = new bootstrap.Toast(el, { delay: 3800 }); t.show(); el.addEventListener('hidden.bs.toast', () => el.remove()); }
    else { setTimeout(() => el.remove(), 3800); }
  }
  window.appToast = toast;

  async function apiFetch(url, options = {}) {
    const headers = new Headers(options.headers || {});
    headers.set('X-Requested-With', 'XMLHttpRequest');
    headers.set('Accept', 'application/json');
    if (!['GET', 'HEAD'].includes((options.method || 'GET').toUpperCase())) headers.set('X-CSRF-Token', csrf());
    const response = await fetch(url, { ...options, headers, credentials: 'same-origin' });
    let payload;
    try { payload = await response.json(); } catch (_) { payload = { success: false, message: `\u8bf7\u6c42\u5931\u8d25\uff08HTTP ${response.status}\uff09` }; }
    if (!response.ok || !payload.success) throw new Error(payload.message || `\u8bf7\u6c42\u5931\u8d25\uff08HTTP ${response.status}\uff09`);
    return payload;
  }
  window.appFetch = apiFetch;

  function formBody(form, paramsOnly = false) {
    const data = new FormData(form);
    if (!paramsOnly && (form.enctype || '').toLowerCase() === 'multipart/form-data') return data;
    const params = new URLSearchParams();
    data.forEach((value, key) => { if (typeof value === 'string') params.append(key, value); });
    return params;
  }

  document.querySelectorAll('form[data-ajax="true"]').forEach(form => {
    form.addEventListener('submit', async event => {
      event.preventDefault();
      if (form.dataset.confirm && !window.confirm(form.dataset.confirm)) return;
      const buttons = form.querySelectorAll('button[type="submit"]');
      buttons.forEach(b => b.disabled = true);
      try {
        const payload = await apiFetch(form.action, { method: (form.method || 'POST').toUpperCase(), body: formBody(form) });
        toast(payload.message || '\u64cd\u4f5c\u6210\u529f');
        if (form.dataset.revealPassword && payload.data && payload.data.temporaryPassword) {
          const box = document.getElementById('secretBox'); const value = document.getElementById('secretValue');
          if (box && value) { value.textContent = payload.data.temporaryPassword; box.classList.remove('d-none'); }
          return;
        }
        const target = form.dataset.successRedirect;
        if (target) setTimeout(() => { window.location.href = target; }, 350);
        else if (form.dataset.reload === 'true') setTimeout(() => window.location.reload(), 350);
        else form.reset();
      } catch (error) { toast(error.message || '\u64cd\u4f5c\u5931\u8d25', 'danger'); }
      finally { buttons.forEach(b => b.disabled = false); }
    });
  });

  document.querySelectorAll('form[data-confirm]:not([data-ajax="true"])').forEach(form => {
    form.addEventListener('submit', event => { if (!window.confirm(form.dataset.confirm)) event.preventDefault(); });
  });

  const secretClose = document.getElementById('secretClose');
  if (secretClose) secretClose.addEventListener('click', () => document.getElementById('secretBox').classList.add('d-none'));

  document.querySelectorAll('.pagination-link').forEach(link => {
    link.addEventListener('click', event => {
      if (link.closest('.disabled')) { event.preventDefault(); return; }
      event.preventDefault();
      const url = new URL(window.location.href);
      url.searchParams.set('page', link.dataset.page || '1');
      if (link.dataset.size) url.searchParams.set('pageSize', link.dataset.size);
      window.location.href = url.toString();
    });
  });

  document.querySelectorAll('input[type="file"][data-image-input]').forEach(input => {
    const preview = document.getElementById(input.dataset.imageInput);
    const validate = () => {
      const files = Array.from(input.files || []);
      const maxFiles = Number(input.dataset.maxFiles || 3), maxBytes = Number(input.dataset.maxBytes || 2097152);
      let error = '';
      if (files.length > maxFiles) error = `\u6700\u591a\u9009\u62e9 ${maxFiles} \u5f20\u56fe\u7247`;
      const tooLarge = files.find(f => f.size > maxBytes);
      if (tooLarge) error = `\u56fe\u7247 ${tooLarge.name} \u8d85\u8fc7\u5927\u5c0f\u9650\u5236`;
      if (preview) {
        preview.innerHTML = '';
        files.forEach(file => {
          const chip = document.createElement('span'); chip.className = 'badge text-bg-light border me-1 mb-1'; chip.textContent = `${file.name} (${Math.ceil(file.size / 1024)} KB)`; preview.appendChild(chip);
        });
      }
      if (error) { input.value = ''; toast(error, 'danger'); }
    };
    input.addEventListener('change', validate);
  });

  document.querySelectorAll('[data-ajax-action]').forEach(button => {
    button.addEventListener('click', async () => {
      const form = button.dataset.form ? document.getElementById(button.dataset.form) : null;
      if (!form) return;
      button.disabled = true;
      try {
        const payload = await apiFetch(button.dataset.ajaxAction, { method: (form.method || 'POST').toUpperCase(), body: formBody(form) });
        const output = button.dataset.output ? document.getElementById(button.dataset.output) : null;
        const data = payload.data || {};
        if (output && data.riskLevel) {
          output.textContent = `\u98ce\u9669\uff1a${data.riskLevel}${data.riskReason ? ' \u00b7 ' + data.riskReason : ''}`;
          output.className = `badge ${data.riskLevel === 'high' ? 'text-bg-danger' : (data.riskLevel === 'medium' ? 'text-bg-warning' : 'text-bg-success')}`;
        }
        toast(payload.message || '\u64cd\u4f5c\u5b8c\u6210');
        if (button.dataset.reloadAfter === 'true') setTimeout(() => window.location.reload(), 700);
      } catch (error) { toast(error.message || '\u64cd\u4f5c\u5931\u8d25', 'danger'); }
      finally { button.disabled = false; }
    });
  });

  const previewButton = document.getElementById('aiPreviewButton');
  if (previewButton) {
    previewButton.addEventListener('click', async () => {
      const form = document.getElementById(previewButton.dataset.form);
      const output = document.getElementById(previewButton.dataset.output);
      if (!form || !output) return;
      previewButton.disabled = true; output.textContent = '\u6b63\u5728\u5206\u6790\uff0c\u8bf7\u7a0d\u5019\u2026';
      try {
        const payload = await apiFetch(`${ctx}/ai/preview`, { method: 'POST', body: formBody(form, true) });
        const data = payload.data || {};
        output.innerHTML = '';
        const select = form.querySelector('[name="categoryId"]');
        let applied = false;
        if (data.categoryId && select) {
          const option = Array.from(select.options).find(item => item.value === String(data.categoryId));
          if (option) { select.value = option.value; applied = true; }
        }
        const title = document.createElement('div');
        title.className = 'fw-semibold mb-1';
        if (data.categorySuggestion) title.textContent = `建议分类：${data.categorySuggestion}${applied ? '（已填入表单）' : ''}`;
        else title.textContent = data.degraded ? '规则检查结果' : '未匹配到现有分类，请手动选择';
        output.appendChild(title);
        const lines = [];
        if (data.keywords && data.keywords.length) lines.push(`关键词：${data.keywords.join('、')}`);
        if (data.missingFields && data.missingFields.length) lines.push(`建议补充：${data.missingFields.join('、')}`);
        if (data.degraded) lines.push('当前为规则匹配结果');
        if (!lines.length) lines.push('信息完整，暂无补充建议');
        const p = document.createElement('div');
        p.className = 'small text-secondary';
        p.textContent = lines.join('；');
        output.appendChild(p);
      } catch (error) { output.textContent = error.message || 'AI 预览失败，请稍后重试'; }
      finally { previewButton.disabled = false; }
    });
  }

  document.querySelectorAll('.datetime-field').forEach(field => {
    const input = field.querySelector('input[type="datetime-local"]');
    if (!input) return;
    const sync = () => field.classList.toggle('has-value', Boolean(input.value));
    input.addEventListener('input', sync);
    input.addEventListener('change', sync);
    if (input.form) input.form.addEventListener('reset', () => setTimeout(sync, 0));
    sync();
  });
})();
