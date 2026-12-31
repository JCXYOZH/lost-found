(() => {
  'use strict';

  const ready = fn => { if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', fn, { once: true }); else fn(); };
  const NEW_PWD = /^(password|newPassword)$/;

  ready(() => {
    /* ---------- 通用工具 ---------- */
    function labelText(el) {
      const id = el.getAttribute('id');
      const label = id ? document.querySelector(`label[for="${CSS.escape(id)}"]`) : null;
      if (!label) return el.getAttribute('aria-label') || '该字段';
      const t = Array.from(label.childNodes).filter(n => n.nodeType === 3).map(n => n.textContent).join('').trim();
      return t || label.textContent.replace(/\*/g, '').replace(/（选填）/g, '').trim() || '该字段';
    }

    function fieldError(el) {
      if (!el || el.type === 'hidden' || el.type === 'button' || el.type === 'submit' || el.disabled) return '';
      const form = el.form;
      const raw = el.value || '';
      const val = raw.trim();
      const max = el.getAttribute('maxlength');
      if (el.required && !val) return `${labelText(el)}不能为空`;
      if (!val) return '';

      if (form && /\/user\/register$/.test(form.action) && el.name === 'username') {
        if (!/^[A-Za-z0-9_]{4,30}$/.test(val)) return '用户名须为 4–30 位字母、数字或下划线';
      }
      if (el.name === 'confirmPassword' && form) {
        const pwd = form.querySelector('input[name="password"], input[name="newPassword"]');
        if (pwd && raw !== pwd.value) return '两次输入的密码不一致';
      }
      const isNewPwd = el.type === 'password' && (el.autocomplete === 'new-password' || (NEW_PWD.test(el.name) && el.name !== 'currentPassword' && form && !/\/login$/.test(form.action)));
      if (isNewPwd && (raw.length < 8 || raw.length > 72 || !/[A-Za-z]/.test(raw) || !/[0-9]/.test(raw))) {
        return '密码须为 8–72 位，且同时包含字母和数字';
      }
      if (el.name === 'nickname' && el.required && val.length > 50) return '昵称最长 50 个字符';
      if (el.name === 'result' && form && form.querySelector('select[name="decision"]')?.value === 'process' && !val) return '确认举报时请填写处理结果';
      if (el.type === 'email' && (val.length > 120 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val))) return '请输入有效的邮箱地址';
      if (el.name === 'phone' && !/^[0-9+\- ]{6,30}$/.test(val)) return '手机号格式不正确（6–30 位数字，可含 +、- 或空格）';

      if (max && raw.length > Number(max)) return `${labelText(el)}最多 ${max} 个字符`;
      if (el.minLength > 0 && raw.length < el.minLength) return `${labelText(el)}至少输入 ${el.minLength} 个字符`;
      if (el.validity && el.validity.patternMismatch) return `${labelText(el)}格式不符合要求`;
      return '';
    }

    function findErrNode(el) {
      return el.parentElement.querySelector(`.invalid-feedback[data-for="${el.getAttribute('id') || el.name}"]`) || null;
    }

    function showFieldError(el, msg) {
      el.classList.add('is-invalid');
      el.classList.remove('is-valid');
      el.setAttribute('aria-invalid', 'true');
      let box = findErrNode(el);
      if (!box) {
        box = document.createElement('div');
        box.className = 'invalid-feedback custom-invalid-feedback';
        box.dataset.for = el.getAttribute('id') || el.name;
        box.id = 'err-' + (el.getAttribute('id') || el.name).replace(/[^\w-]/g, '');
        box.setAttribute('role', 'alert');
        el.insertAdjacentElement('afterend', box);
      }
      box.textContent = msg;
      box.style.display = 'block';
      if (!el.hasAttribute('data-orig-desc')) el.setAttribute('data-orig-desc', el.getAttribute('aria-describedby') || '');
      el.setAttribute('aria-describedby', box.id);
    }

    function clearFieldError(el) {
      if (!el.classList.contains('is-invalid') && !findErrNode(el)) return;
      el.classList.remove('is-invalid');
      el.removeAttribute('aria-invalid');
      const box = findErrNode(el);
      if (box) box.remove();
      const desc = el.getAttribute('aria-describedby');
      if (desc && desc.startsWith('err-')) { const orig = el.getAttribute('data-orig-desc') || ''; if (orig) el.setAttribute('aria-describedby', orig); else el.removeAttribute('aria-describedby'); el.removeAttribute('data-orig-desc'); }
    }

    function validateField(el, focusInvalid) {
      const msg = fieldError(el);
      if (msg) { showFieldError(el, msg); if (focusInvalid) el.focus({ preventScroll: false }); return false; }
      clearFieldError(el);
      return true;
    }

    /* ---------- 密码强度与安全指引 ---------- */
    function pwdScore(v) {
      const lenOk = v.length >= 8 && v.length <= 72;
      const letter = /[A-Za-z]/.test(v);
      const digit = /[0-9]/.test(v);
      const complex = (/[A-Z]/.test(v) && /[a-z]/.test(v)) || /[^A-Za-z0-9]/.test(v);
      const len12 = v.length >= 12;
      let level = 0, label = '未输入', color = 'muted';
      if (v) {
        const reqOk = lenOk && letter && digit;
        if (!reqOk) { level = 1; label = '弱'; color = 'danger'; }
        else {
          level = 2; label = '中等'; color = 'amber';
          if (v.length >= 10 || complex) { level = 3; label = '强'; color = 'teal'; }
          if ((len12 && complex) || v.length >= 16) { level = 4; label = '极强'; color = 'green'; }
        }
      }
      return { lenOk, letter, digit, complex, level, label, color };
    }

    function buildMeterHTML(meterId) {
      return `<div class="pwd-strength" data-pwd-meter="${meterId}" aria-live="polite">` +
        `<div class="pwd-strength-head"><span class="pwd-strength-title">密码强度</span><span class="pwd-strength-badge" data-pwd-label>未输入</span></div>` +
        `<div class="pwd-bar" data-level="0"><i></i><i></i><i></i><i></i></div>` +
        `<ul class="pwd-checklist">` +
        `<li data-rule="lenOk"><span class="rule-dot"></span>8 位以上（必选）</li>` +
        `<li data-rule="letter"><span class="rule-dot"></span>包含字母（必选）</li>` +
        `<li data-rule="digit"><span class="rule-dot"></span>包含数字（必选）</li>` +
        `<li data-rule="complex" class="rule-bonus"><span class="rule-dot"></span>大小写/符号更安全</li>` +
        `</ul></div>`;
    }

    function bindMeter(pwdInput, meterEl) {
      if (!pwdInput || !meterEl) return;
      const bar = meterEl.querySelector('.pwd-bar');
      const label = meterEl.querySelector('[data-pwd-label]');
      const items = {};
      meterEl.querySelectorAll('[data-rule]').forEach(li => { items[li.dataset.rule] = li; });
      const update = () => {
        const v = pwdInput.value || '';
        const s = pwdScore(v);
        bar.dataset.level = String(s.level);
        bar.dataset.tone = s.color;
        label.dataset.tone = s.color;
        label.textContent = s.label;
        ['lenOk', 'letter', 'digit', 'complex'].forEach(k => {
          items[k].classList.toggle('is-met', !!v && s[k]);
          items[k].classList.toggle('is-missing', !!v && k !== 'complex' && !s[k]);
        });
      };
      pwdInput.addEventListener('input', () => {
        update();
        if (meterEl._onPwdInput) meterEl._onPwdInput();
      });
      update();
    }

    // 注册页静态 meter
    document.querySelectorAll('[data-pwd-meter]').forEach(meter => {
      const input = document.getElementById(meter.dataset.pwdMeter);
      bindMeter(input, meter);
    });

    // 修改密码页自动注入 meter（不改模板表单结构）
    document.querySelectorAll('form[action$="/user/password/update"]').forEach(form => {
      const pwd = form.querySelector('input[name="newPassword"]');
      if (!pwd || form.querySelector('[data-pwd-meter]')) return;
      const wrap = document.createElement('div');
      wrap.innerHTML = buildMeterHTML('newPasswordAuto');
      const meter = wrap.firstElementChild;
      meter.dataset.pwdMeter = '';
      const fieldBox = pwd.closest('.mb-3') || pwd.parentElement;
      fieldBox.appendChild(meter);
      bindMeter(pwd, meter);
    });

    // 确认密码实时一致性提示
    document.querySelectorAll('input[name="confirmPassword"]').forEach(confirmEl => {
      const form = confirmEl.form;
      const pwd = form && form.querySelector('input[name="password"], input[name="newPassword"]');
      if (!pwd) return;
      const hint = document.createElement('div');
      hint.className = 'pwd-match-hint form-text';
      hint.setAttribute('aria-live', 'polite');
      confirmEl.insertAdjacentElement('afterend', hint);
      const updateHint = () => {
        const v = confirmEl.value;
        hint.classList.remove('text-success', 'text-danger', 'text-secondary');
        if (!v) { hint.classList.add('text-secondary'); hint.textContent = '再次输入以确认密码一致'; }
        else if (v === pwd.value) { hint.classList.add('text-success'); hint.textContent = '✓ 两次密码输入一致'; }
        else { hint.classList.add('text-danger'); hint.textContent = '与上方密码不一致'; }
      };
      confirmEl.addEventListener('input', updateHint);
      pwd.addEventListener('input', updateHint);
      updateHint();
    });

    /* ---------- 分步注册（无 JS 时完整表单回退） ---------- */
    const regForm = document.querySelector('form[action$="/user/register"]');
    let wizardApi = null;
    if (regForm) {
      const p1 = regForm.querySelector('[data-step-panel="1"]');
      const p2 = regForm.querySelector('[data-step-panel="2"]');
      const card = regForm.closest('.narrow-card');
      const progress = card.querySelector('.wizard-progress');
      const extNav = card.querySelector('.wizard-external-nav');
      const btnPrev = extNav.querySelector('[data-wizard-prev]');
      const btnNext = extNav.querySelector('[data-wizard-next]');
      const summary = p2.querySelector('[data-step-summary]');
      const steps = progress.querySelectorAll('[data-step-indicator]');
      const fill = progress.querySelector('.wizard-progress-fill');
      let current = 1;

      regForm.classList.add('wizard-ready');
      regForm.classList.add('wizard-at-step-1');
      extNav.hidden = false;

      function goToStep(n, moveFocus = true) {
        current = n;
        regForm.classList.toggle('wizard-at-step-1', n === 1);
        regForm.classList.toggle('wizard-at-step-2', n === 2);
        p1.classList.toggle('is-active', n === 1);
        p2.classList.toggle('is-active', n === 2);
        steps.forEach(s => {
          const sn = Number(s.dataset.stepIndicator);
          s.classList.toggle('is-active', sn === n);
          s.classList.toggle('is-done', sn < n);
          s.setAttribute('aria-current', sn === n ? 'step' : 'false');
        });
        if (fill) fill.style.width = n === 2 ? '100%' : '50%';
        btnPrev.hidden = n !== 2;
        btnNext.hidden = n !== 1;
        if (n === 2 && summary) {
          const uname = regForm.querySelector('input[name="username"]').value.trim();
          const st = pwdScore(regForm.querySelector('input[name="password"]').value).label;
          summary.textContent = `登录账号：${uname || '未填写'} · 密码强度：${st}（账号信息已就绪，联系方式可按需选填）`;
        }
        if (moveFocus) { const first = (n === 1 ? p1 : p2).querySelector('input:not([type="hidden"])'); if (first) first.focus({ preventScroll: true }); }
      }

      function fieldsIn(panel) {
        return Array.from(panel.querySelectorAll('input:not([type="hidden"])')).filter(el => !el.readOnly);
      }

      function validateStep(n, focusFirst = true) {
        const panel = n === 1 ? p1 : p2;
        let firstBad = null;
        fieldsIn(panel).forEach(el => {
          const ok = validateField(el, false);
          if (!ok && !firstBad) firstBad = el;
        });
        // 交叉校验确认密码即使只在 step1 也覆盖
        if (focusFirst && firstBad) { activateStepOf(firstBad); firstBad.focus({ preventScroll: false }); }
        return !firstBad;
      }

      function activateStepOf(el) {
        if (p1.contains(el)) goToStep(1);
        else if (p2.contains(el)) goToStep(2);
      }

      btnNext.addEventListener('click', () => {
        clearSummaryError(regForm);
        if (validateStep(1)) goToStep(2);
      });
      btnPrev.addEventListener('click', () => {
        clearSummaryError(regForm);
        goToStep(1);
      });

      regForm.addEventListener('submit', event => {
        if (current === 1) {
          event.preventDefault();
          event.stopImmediatePropagation();
          if (validateStep(1)) goToStep(2);
          return;
        }
        if (!validateStep(2, false)) {
          event.preventDefault(); event.stopImmediatePropagation();
          const bad = p2.querySelector('.is-invalid');
          if (bad) bad.focus({ preventScroll: false });
          return;
        }
        if (!validateStep(1, false)) {
          event.preventDefault(); event.stopImmediatePropagation();
          goToStep(1);
          const bad = p1.querySelector('.is-invalid');
          if (bad) bad.focus({ preventScroll: false });
          return;
        }
      }, true); // 捕获阶段先于 app.js 的冒泡监听执行

      goToStep(1, false);
      wizardApi = { activateStepOf, validateStep };
    }

    /* ---------- 行内实时校验与提交拦截 ---------- */
    let lastSubmittedForm = null;
    document.querySelectorAll('form[data-ajax="true"]').forEach(form => {
      form.noValidate = true;
      form.querySelectorAll('input, select, textarea').forEach(el => {
        if (el.type === 'hidden' || el.type === 'submit' || el.type === 'file') return;
        el.addEventListener('blur', () => {
          el.dataset.p5Touched = '1';
          validateField(el, false);
        });
        el.addEventListener('input', () => {
          if (el.classList.contains('is-invalid')) validateField(el, false);
        });
        el.addEventListener('change', () => {
          if (el.dataset.p5Touched) validateField(el, false);
        });
      });

      // 非注册表单（登录、改密、发布等）统一提交前中文行内校验
      if (form !== regForm) {
        form.addEventListener('submit', event => {
          const controls = Array.from(form.querySelectorAll('input, select, textarea')).filter(el => el.type !== 'hidden' && el.type !== 'submit' && el.type !== 'file' && el.type !== 'button');
          let firstBad = null;
          controls.forEach(el => {
            if (!validateField(el, false) && !firstBad) firstBad = el;
          });
          if (firstBad) {
            event.preventDefault(); event.stopImmediatePropagation();
            firstBad.focus({ preventScroll: false });
            return;
          }
          clearSummaryError(form);
          lastSubmittedForm = form;
        }, true);
      } else {
        form.addEventListener('submit', () => { clearSummaryError(form); lastSubmittedForm = form; }, true);
      }
    });

    /* ---------- 服务端错误持久红条 + 自动定位字段/步骤 ---------- */
    function summaryBox(form) {
      let box = form.querySelector(':scope > .form-error-summary');
      if (!box) {
        box = document.createElement('div');
        box.className = 'form-error-summary';
        box.setAttribute('role', 'alert');
        box.hidden = true;
        form.insertBefore(box, form.firstChild);
      }
      return box;
    }
    function clearSummaryError(form) {
      if (!form) return;
      const box = form.querySelector(':scope > .form-error-summary');
      if (box) { box.hidden = true; box.textContent = ''; }
    }

    function showServerError(msg) {
      const form = (lastSubmittedForm && document.contains(lastSubmittedForm)) ? lastSubmittedForm
        : document.querySelector('form[data-ajax="true"]');
      if (!form) return;
      // 按错误文案匹配字段并切换分步、标红（命中字段时优先在字段旁展示，避免摘要条重复同一文案）
      let targets = [];
      if (/两次输入/.test(msg)) targets = [form.querySelector('input[name="confirmPassword"]')];
      else if (/用户名/.test(msg) && !/密码/.test(msg)) targets = [form.querySelector('input[name="username"]')];
      else if (/昵称/.test(msg)) targets = [form.querySelector('input[name="nickname"]')];
      else if (/邮箱或手机号/.test(msg)) targets = [form.querySelector('input[name="email"]'), form.querySelector('input[name="phone"]')];
      else if (/邮箱/.test(msg)) targets = [form.querySelector('input[name="email"]')];
      else if (/手机号|联系电话/.test(msg)) targets = [form.querySelector('input[name="phone"]')];
      else if (/当前密码/.test(msg)) targets = [form.querySelector('input[name="currentPassword"]')];
      else if (/密码/.test(msg)) targets = [form.querySelector('input[name="password"], input[name="newPassword"]')];
      targets = targets.filter(Boolean);

      if (targets.length) {
        clearSummaryError(form);
        targets.forEach(el => showFieldError(el, msg));
        const firstTarget = targets[0];
        if (wizardApi && regForm && form === regForm) wizardApi.activateStepOf(firstTarget);
        setTimeout(() => { try { firstTarget.focus({ preventScroll: true }); } catch (_) {} }, 30);
        return;
      }

      const box = summaryBox(form);
      box.textContent = '';
      const icon = document.createElement('span');
      icon.className = 'form-error-icon';
      icon.setAttribute('aria-hidden', 'true');
      icon.textContent = '!';
      const text = document.createElement('span');
      text.className = 'form-error-text';
      text.textContent = msg;
      const close = document.createElement('span');
      close.className = 'form-error-close';
      close.setAttribute('role', 'button');
      close.setAttribute('tabindex', '0');
      close.setAttribute('aria-label', '关闭错误提示');
      close.textContent = '×';
      close.addEventListener('click', () => clearSummaryError(form));
      close.addEventListener('keydown', e => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); clearSummaryError(form); } });
      box.append(icon, text, close);
      box.hidden = false;
      box.classList.remove('summary-enter');
      void box.offsetWidth;
      box.classList.add('summary-enter');
      const r = box.getBoundingClientRect();
      if (r.top < 70 || r.top > window.innerHeight - 80) box.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    }

    if (document.body) {
      const mo = new MutationObserver(muts => {
        for (const m of muts) {
          m.addedNodes.forEach(node => {
            if (!(node instanceof HTMLElement)) return;
            const toasts = node.matches('.toast.text-bg-danger') ? [node] : Array.from(node.querySelectorAll('.toast.text-bg-danger'));
            toasts.forEach(t => {
              const body = t.querySelector('.toast-body');
              const msg = body ? body.textContent.trim() : t.textContent.trim();
              if (msg) showServerError(msg);
            });
          });
        }
      });
      mo.observe(document.body, { childList: true, subtree: true });
    }

    /* ---------- 提交按钮加载状态（配合 app.js 的 disabled 控制） ---------- */
    function loadingLabel(btn) {
      const t = (btn.dataset.originalLabel || btn.textContent).trim();
      if (t.includes('登录')) return '登录中…';
      if (t.includes('注册')) return '注册中…';
      if (t.includes('保存') || t.includes('发布')) return '保存中…';
      if (t.includes('修改') || t.includes('更新')) return '提交中…';
      return '处理中…';
    }
    function syncBtn(btn) {
      if (!(btn instanceof HTMLButtonElement)) return;
      if (btn.type !== 'submit') return;
      if (btn.disabled) {
        if (!btn.classList.contains('btn-loading')) {
          if (!btn.dataset.origHtml) btn.dataset.origHtml = btn.innerHTML;
          btn.dataset.originalLabel = btn.textContent.trim();
          btn.classList.add('btn-loading');
          btn.setAttribute('aria-busy', 'true');
          const sp = document.createElement('span');
          sp.className = 'spinner-border spinner-border-sm me-2';
          sp.setAttribute('aria-hidden', 'true');
          const tx = document.createElement('span');
          tx.textContent = loadingLabel(btn);
          btn.replaceChildren(sp, tx);
        }
      } else if (btn.classList.contains('btn-loading')) {
        btn.classList.remove('btn-loading');
        btn.removeAttribute('aria-busy');
        if (btn.dataset.origHtml) btn.innerHTML = btn.dataset.origHtml;
        delete btn.dataset.origHtml;
      }
    }
    const btnObs = new MutationObserver(muts => {
      muts.forEach(m => {
        if (m.type === 'attributes' && m.target instanceof HTMLButtonElement) syncBtn(m.target);
      });
    });
    btnObs.observe(document.body, { attributes: true, attributeFilter: ['disabled'], subtree: true });
  });
})();
