let selectedMethod = 'UPI';
let razorpayEnabled = false;
let razorpayKeyId = '';

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  initNavbar();
  await loadPaymentConfig();
  initPaymentMethods();
  await loadOrderSummary();

  document.getElementById('pay-btn').addEventListener('click', handleCheckout);
  document.getElementById('success-dashboard-btn').addEventListener('click', () => {
    window.location.href = 'dashboard.html';
  });
});

async function loadPaymentConfig() {
  try {
    const config = await apiRequest('/api/payment/config');
    razorpayEnabled = config.razorpayEnabled;
    razorpayKeyId = config.razorpayKeyId || '';

    const banner = document.getElementById('payment-mode-banner');
    if (banner) {
      banner.textContent = razorpayEnabled
        ? '💳 Real payments via Razorpay (UPI, Cards, Net Banking)'
        : '🧪 Demo mode — mock payment (add Razorpay keys in .env for real payments)';
    }
  } catch {
    /* use mock payment */
  }
}

function initPaymentMethods() {
  const options = document.querySelectorAll('.payment-method-option');
  const panels = document.querySelectorAll('.payment-form-panel');

  options.forEach(option => {
    option.addEventListener('click', () => {
      selectedMethod = option.dataset.method;
      options.forEach(o => o.classList.remove('selected'));
      option.classList.add('selected');
      option.querySelector('input[type="radio"]').checked = true;
      panels.forEach(p => p.classList.remove('active'));
      const panel = document.getElementById(`panel-${selectedMethod.toLowerCase().replace(/_/g, '-')}`);
      if (panel) panel.classList.add('active');
    });
  });

  options[0]?.click();
}

async function loadOrderSummary() {
  const tbody = document.getElementById('order-items');
  tbody.innerHTML = '<tr><td colspan="3" class="loading-spinner"><div class="spinner"></div></td></tr>';

  try {
    const data = await apiRequest('/api/cart');
    const items = data?.items || [];

    if (!items.length) {
      showToast('Your cart is empty', 'error');
      setTimeout(() => { window.location.href = 'cart.html'; }, 1500);
      return;
    }

    let subtotal = 0;
    tbody.innerHTML = items.map(item => {
      const lineTotal = parseFloat(item.lineTotal || 0);
      subtotal += lineTotal;
      return `<tr>
        <td>${escapeHtml(item.productName)}</td>
        <td>${item.quantity}</td>
        <td>${formatPrice(lineTotal)}</td>
      </tr>`;
    }).join('');

    document.getElementById('checkout-subtotal').textContent = formatPrice(subtotal);
    document.getElementById('checkout-tax').textContent = formatPrice(0);
    document.getElementById('checkout-total').textContent = formatPrice(subtotal);
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function handleCheckout() {
  const payBtn = document.getElementById('pay-btn');
  payBtn.disabled = true;
  payBtn.textContent = 'Processing…';

  try {
    if (razorpayEnabled && razorpayKeyId) {
      await payWithRazorpay(payBtn);
    } else {
      await payWithMock(payBtn);
    }
  } catch (err) {
    showToast(err.message || 'Payment failed', 'error');
    payBtn.disabled = false;
    payBtn.textContent = razorpayEnabled ? 'Pay with Razorpay' : 'Complete Payment';
  }
}

async function payWithRazorpay(payBtn) {
  const orderData = await apiRequest('/api/payment/razorpay/create-order', { method: 'POST' });

  return new Promise((resolve, reject) => {
    const script = document.createElement('script');
    script.src = 'https://checkout.razorpay.com/v1/checkout.js';
    script.onload = () => {
      const options = {
        key: orderData.razorpayKeyId || razorpayKeyId,
        amount: Math.round(parseFloat(orderData.amount) * 100),
        currency: orderData.currency || 'INR',
        name: 'LiquorLux',
        description: 'Premium Spirits Order',
        order_id: orderData.razorpayOrderId,
        prefill: {
          name: orderData.customerName,
          email: orderData.customerEmail,
          contact: orderData.customerPhone
        },
        theme: { color: '#c9a962' },
        handler: async (response) => {
          try {
            const result = await apiRequest('/api/payment/razorpay/verify', {
              method: 'POST',
              body: {
                razorpayOrderId: response.razorpay_order_id,
                razorpayPaymentId: response.razorpay_payment_id,
                razorpaySignature: response.razorpay_signature,
                paymentMethod: selectedMethod
              }
            });
            showSuccess(result);
            resolve();
          } catch (e) {
            reject(e);
          }
        },
        modal: {
          ondismiss: () => {
            payBtn.disabled = false;
            payBtn.textContent = 'Pay with Razorpay';
            reject(new Error('Payment cancelled'));
          }
        }
      };
      new Razorpay(options).open();
    };
    script.onerror = () => reject(new Error('Failed to load Razorpay'));
    document.body.appendChild(script);
  });
}

async function payWithMock(payBtn) {
  const payload = { paymentMethod: selectedMethod };

  if (selectedMethod === 'UPI') {
    const upiId = document.getElementById('upi-id')?.value.trim();
    if (!upiId) { showToast('Enter UPI ID', 'error'); payBtn.disabled = false; payBtn.textContent = 'Complete Payment'; return; }
    payload.upiId = upiId;
  } else if (selectedMethod === 'NET_BANKING') {
    const bank = document.getElementById('bank-select')?.value;
    if (!bank) { showToast('Select a bank', 'error'); payBtn.disabled = false; payBtn.textContent = 'Complete Payment'; return; }
    payload.bankCode = bank;
  } else if (selectedMethod === 'CREDIT_DEBIT_CARD') {
    const cardNumber = document.getElementById('card-number')?.value.replace(/\s/g, '');
    const cvv = document.getElementById('card-cvv')?.value.trim();
    const name = document.getElementById('card-name')?.value.trim();
    const expiry = document.getElementById('card-expiry')?.value.trim();
    if (!cardNumber || !cvv || !name || !expiry) {
      showToast('Fill all card details', 'error');
      payBtn.disabled = false;
      payBtn.textContent = 'Complete Payment';
      return;
    }
    payload.cardNumber = cardNumber;
    payload.cvv = cvv;
    payload.cardHolderName = name;
    payload.expiry = expiry;
  }

  const result = await apiRequest('/api/payment/checkout', { method: 'POST', body: payload });
  showSuccess(result);
  payBtn.disabled = false;
  payBtn.textContent = 'Complete Payment';
}

function showSuccess(result) {
  document.getElementById('success-order-id').textContent = result.orderId || '—';
  document.getElementById('success-transaction-id').textContent = result.transactionId || '—';
  document.getElementById('success-amount').textContent = formatPrice(result.totalAmount || 0);
  document.getElementById('success-modal').classList.add('active');
  document.dispatchEvent(new Event('cartUpdated'));
}

function escapeHtml(str) {
  const d = document.createElement('div');
  d.textContent = str || '';
  return d.innerHTML;
}
