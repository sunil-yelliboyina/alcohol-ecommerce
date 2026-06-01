document.addEventListener('DOMContentLoaded', () => {
  const signInTab = document.getElementById('tab-signin');
  const signUpTab = document.getElementById('tab-signup');
  const signInForm = document.getElementById('signin-form');
  const signUpForm = document.getElementById('signup-form');
  const otpForm = document.getElementById('otp-form');

  let otpSessionId = null;

  if (Auth.isAuthenticated()) {
    window.location.href = 'dashboard.html';
    return;
  }

  function switchTab(tab) {
    const isSignIn = tab === 'signin';
    signInTab.classList.toggle('active', isSignIn);
    signUpTab.classList.toggle('active', !isSignIn);
    signInForm.classList.toggle('active', isSignIn);
    signUpForm.classList.toggle('active', !isSignIn);
    otpForm.classList.remove('active');
    document.getElementById('signin-error').textContent = '';
    document.getElementById('signup-error').textContent = '';
  }

  function showOtpStep(data) {
    otpSessionId = data.sessionId;
    signInForm.classList.remove('active');
    otpForm.classList.add('active');
    signInTab.classList.add('active');
    signUpTab.classList.remove('active');

    const destParts = [];
    if (data.emailSent) destParts.push(`${data.maskedEmail || 'email'} ✓`);
    else destParts.push(`${data.maskedEmail || 'email'} (pending)`);
    if (data.smsSent) destParts.push(`${data.maskedPhone || 'phone'} ✓`);
    else destParts.push(`${data.maskedPhone || 'phone'} (pending)`);

    document.getElementById('otp-info').textContent = data.message || 'Enter the 6-digit OTP sent to your registered contacts.';
    document.getElementById('otp-destinations').textContent = 'Delivered to: ' + destParts.join(' · ');

    const devHint = document.getElementById('otp-dev-hint');
    const otpBox = document.getElementById('otp-display-box');
    const otpCodeEl = document.getElementById('otp-code-large');
    const inAppOtp = data.inAppOtp || data.devOtp;

    if (inAppOtp) {
      otpBox.style.display = 'block';
      otpCodeEl.textContent = inAppOtp;
      devHint.style.display = 'none';
    } else {
      otpBox.style.display = 'none';
    }

    document.getElementById('otp-input').value = '';
    document.getElementById('otp-error').textContent = '';
    document.getElementById('otp-input').focus();
  }

  signInTab.addEventListener('click', () => switchTab('signin'));
  signUpTab.addEventListener('click', () => switchTab('signup'));

  document.getElementById('otp-autofill-btn')?.addEventListener('click', () => {
    const code = document.getElementById('otp-code-large')?.textContent?.trim();
    if (code && code !== '------') {
      document.getElementById('otp-input').value = code;
      showToast('OTP filled in!', 'success');
    }
  });

  document.getElementById('otp-back-btn').addEventListener('click', () => {
    otpSessionId = null;
    otpForm.classList.remove('active');
    signInForm.classList.add('active');
  });

  signInForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const errorEl = document.getElementById('signin-error');
    const btn = document.getElementById('signin-btn');
    errorEl.textContent = '';

    const identifier = document.getElementById('signin-identifier').value.trim();
    const password = document.getElementById('signin-password').value;

    if (!identifier || !password) {
      errorEl.textContent = 'Please fill in all fields.';
      return;
    }

    btn.disabled = true;
    btn.textContent = 'Sending OTP…';

    try {
      const data = await apiRequest('/api/auth/login/send-otp', {
        method: 'POST',
        body: { identifier, password }
      });

      showToast('OTP sent to your email and phone!', 'success');
      showOtpStep(data);
    } catch (err) {
      errorEl.textContent = err.message || 'Sign in failed. Please try again.';
    } finally {
      btn.disabled = false;
      btn.textContent = 'Sign In';
    }
  });

  otpForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const errorEl = document.getElementById('otp-error');
    const btn = document.getElementById('otp-verify-btn');
    errorEl.textContent = '';

    const otp = document.getElementById('otp-input').value.trim();

    if (!otp || otp.length !== 6) {
      errorEl.textContent = 'Please enter the 6-digit OTP.';
      return;
    }

    btn.disabled = true;
    btn.textContent = 'Verifying…';

    try {
      const data = await apiRequest('/api/auth/login/verify-otp', {
        method: 'POST',
        body: { sessionId: otpSessionId, otp }
      });

      Auth.setToken(data.token);
      Auth.setUser({ userId: data.userId, email: data.email, phone: data.phone });

      showToast('Welcome back!', 'success');
      window.location.href = 'dashboard.html';
    } catch (err) {
      errorEl.textContent = err.message || 'Invalid OTP. Please try again.';
    } finally {
      btn.disabled = false;
      btn.textContent = 'Verify & Login';
    }
  });

  document.getElementById('otp-resend-btn').addEventListener('click', async () => {
    const btn = document.getElementById('otp-resend-btn');
    const errorEl = document.getElementById('otp-error');
    errorEl.textContent = '';

    if (!otpSessionId) {
      errorEl.textContent = 'Session expired. Please sign in again.';
      return;
    }

    btn.disabled = true;
    btn.textContent = 'Resending…';

    try {
      const data = await apiRequest('/api/auth/login/resend-otp', {
        method: 'POST',
        body: { sessionId: otpSessionId }
      });

      showOtpStep(data);
      showToast('New OTP sent!', 'success');
    } catch (err) {
      errorEl.textContent = err.message || 'Could not resend OTP.';
    } finally {
      btn.disabled = false;
      btn.textContent = 'Resend OTP';
    }
  });

  document.getElementById('otp-input').addEventListener('input', (e) => {
    e.target.value = e.target.value.replace(/\D/g, '').slice(0, 6);
  });

  signUpForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const errorEl = document.getElementById('signup-error');
    const btn = document.getElementById('signup-btn');
    errorEl.textContent = '';

    const email = document.getElementById('signup-email').value.trim();
    const phone = document.getElementById('signup-phone').value.trim();
    const password = document.getElementById('signup-password').value;
    const confirm = document.getElementById('signup-confirm').value;

    if (!email || !phone || !password || !confirm) {
      errorEl.textContent = 'Please fill in all fields.';
      return;
    }

    if (password.length < 6) {
      errorEl.textContent = 'Password must be at least 6 characters.';
      return;
    }

    if (password !== confirm) {
      errorEl.textContent = 'Passwords do not match.';
      return;
    }

    btn.disabled = true;
    btn.textContent = 'Creating account…';

    try {
      const data = await apiRequest('/api/auth/register', {
        method: 'POST',
        body: { email, phone, password }
      });

      Auth.setToken(data.token);
      Auth.setUser({ userId: data.userId, email: data.email, phone: data.phone });

      showToast('Account created successfully!', 'success');
      window.location.href = 'dashboard.html';
    } catch (err) {
      errorEl.textContent = err.message || 'Registration failed. Please try again.';
    } finally {
      btn.disabled = false;
      btn.textContent = 'Create Account';
    }
  });
});
