# Real-Time OTP Setup Guide

LiquorLux sends **live OTPs** to the **exact email and phone** you registered with.  
Works with any real Gmail, Yahoo, Outlook email and any real mobile number.

---

## Quick Setup (5 minutes)

### Step 1 — Email OTP via Gmail

1. Go to https://myaccount.google.com/apppasswords  
2. Sign in → create an **App Password** (name it `LiquorLux`)  
3. Copy the 16-character password  
4. Edit `.env`:

```env
MAIL_ENABLED=true
MAIL_USERNAME=your.real.email@gmail.com
MAIL_PASSWORD=xxxx xxxx xxxx xxxx
OTP_DEV_MODE=false
```

---

### Step 2 — SMS OTP (choose one)

#### Option A: Twilio (works worldwide)

1. Sign up free at https://www.twilio.com/try-twilio  
2. Get a free trial phone number from the Twilio Console  
3. Copy **Account SID**, **Auth Token**, and **From Number**  
4. Add to `.env`:

```env
SMS_ENABLED=true
SMS_PROVIDER=twilio
TWILIO_ACCOUNT_SID=ACxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
TWILIO_AUTH_TOKEN=your_auth_token
TWILIO_FROM_NUMBER=+15005550006
```

> Trial accounts can only SMS **verified numbers**. In Twilio Console → Phone Numbers → Verified Caller IDs, add your mobile number first.

#### Option B: MSG91 (best for India)

1. Sign up at https://msg91.com/  
2. Get your **Auth Key** from the dashboard  
3. Add to `.env`:

```env
SMS_ENABLED=true
SMS_PROVIDER=msg91
MSG91_AUTH_KEY=your_auth_key
MSG91_TEMPLATE_ID=your_otp_template_id
```

---

### Step 3 — Restart the app

```powershell
Get-Content .env | ForEach-Object {
  if ($_ -match '^([^#=]+)=(.*)$') {
    [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
  }
}
.\run.bat
```

---

## How Login OTP Works

1. **Sign Up** with your real email + 10-digit phone (e.g. `9876543210`)  
2. **Sign In** with that same email or phone + password  
3. OTP is sent **instantly** to:
   - Your **email inbox** (check spam too)  
   - Your **phone via SMS**  
4. Enter the 6-digit OTP → you're logged in  

Phone formats accepted: `9876543210`, `+919876543210`, `91 98765 43210`

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| No email received | Check spam; verify Gmail App Password (not regular password) |
| No SMS received | Twilio trial: verify your number in Twilio Console first |
| OTP shown on screen only | Set `MAIL_ENABLED=true` and `SMS_ENABLED=true` in `.env` |
| Gmail "Less secure app" error | Use **App Password**, not your normal Gmail password |
| Invalid phone on signup | Use exactly 10 digits for Indian numbers |

---

## Test Without Real SMS/Email

Keep dev mode on:

```env
OTP_DEV_MODE=true
MAIL_ENABLED=false
SMS_ENABLED=false
```

OTP will appear on the login screen and in the server console.
