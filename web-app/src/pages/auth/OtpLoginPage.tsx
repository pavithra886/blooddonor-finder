import { useEffect, useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { KeyRound, Smartphone } from 'lucide-react';
import { AuthShell } from '../../components/auth/AuthShell';
import { Button, ErrorAlert, Input, useToast } from '../../components/ui';
import { useAuth } from '../../context/AuthContext';

export function OtpLoginPage() {
  const { sendOtp, verifyOtp } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [step, setStep] = useState<'phone' | 'verify'>('phone');
  const [phone, setPhone] = useState('');
  const [normalizedPhone, setNormalizedPhone] = useState('');
  const [maskedPhone, setMaskedPhone] = useState('');
  const [otp, setOtp] = useState('');
  const [cooldown, setCooldown] = useState(0);
  const [fieldError, setFieldError] = useState<string | undefined>();
  const [serverError, setServerError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (cooldown <= 0) return;
    const timer = window.setInterval(() => {
      setCooldown((c) => (c > 0 ? c - 1 : 0));
    }, 1000);
    return () => window.clearInterval(timer);
  }, [cooldown]);

  const handleSendOtp = async (e?: FormEvent) => {
    if (e) e.preventDefault();
    if (isSubmitting) return;

    const digits = phone.replace(/\D/g, '');
    if (!phone.trim()) {
      setFieldError('Mobile number is required.');
      return;
    }
    if (digits.length < 10 || digits.length > 15) {
      setFieldError('Enter a valid mobile number (10 to 15 digits).');
      return;
    }

    setIsSubmitting(true);
    setFieldError(undefined);
    setServerError(null);
    try {
      const res = await sendOtp(phone.trim());
      setNormalizedPhone(res.phone);
      setMaskedPhone(res.masked_phone || res.phone);
      setCooldown(res.cooldown || 30);
      setStep('verify');
      showToast(`Verification code sent to ${res.masked_phone || res.phone}.`, 'success');
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Failed to send OTP.';
      setServerError(msg);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleVerifyOtp = async (e: FormEvent) => {
    e.preventDefault();
    if (isSubmitting) return;

    const cleanOtp = otp.trim();
    if (!/^\d{6}$/.test(cleanOtp)) {
      setFieldError('Please enter the 6-digit numeric verification code.');
      return;
    }

    setIsSubmitting(true);
    setFieldError(undefined);
    setServerError(null);
    try {
      const data = await verifyOtp({
        phone: normalizedPhone || phone.trim(),
        otp: cleanOtp,
        code: cleanOtp,
      });
      showToast(`Signed in as ${data.user.full_name}.`, 'success');
      navigate('/', { replace: true });
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'OTP verification failed.';
      setServerError(msg);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <AuthShell
      title={step === 'phone' ? 'Sign in with Phone OTP' : 'Enter Verification Code'}
      subtitle={
        step === 'phone'
          ? 'Enter your mobile number to receive a 6-digit SMS verification code.'
          : `Enter the 6-digit code sent to ${maskedPhone}.`
      }
      footer={
        <p>
          Prefer email sign in?{' '}
          <Link to="/login" className="font-semibold text-[#D32F2F] hover:underline">
            Back to Email Login
          </Link>
        </p>
      }
    >
      {serverError && <ErrorAlert title="OTP Error" message={serverError} />}

      {step === 'phone' ? (
        <form onSubmit={(e) => void handleSendOtp(e)} className="space-y-4" noValidate>
          <Input
            label="Mobile Number"
            type="tel"
            name="phone"
            autoComplete="tel"
            placeholder="+91 98401 23456"
            leftIcon={<Smartphone className="w-4 h-4" />}
            value={phone}
            onChange={(e) => {
              setPhone(e.target.value);
              setFieldError(undefined);
            }}
            error={fieldError}
            helperText="10-digit Indian numbers default to +91."
            disabled={isSubmitting}
          />
          <Button type="submit" variant="secondary" fullWidth isLoading={isSubmitting}>
            Send Verification Code
          </Button>
        </form>
      ) : (
        <form onSubmit={(e) => void handleVerifyOtp(e)} className="space-y-4" noValidate>
          <Input
            label="6-Digit OTP"
            type="text"
            inputMode="numeric"
            maxLength={6}
            name="otp"
            placeholder="123456"
            leftIcon={<KeyRound className="w-4 h-4" />}
            value={otp}
            onChange={(e) => {
              setOtp(e.target.value.replace(/\D/g, '').slice(0, 6));
              setFieldError(undefined);
            }}
            error={fieldError}
            disabled={isSubmitting}
          />

          <Button type="submit" variant="primary" fullWidth isLoading={isSubmitting}>
            Verify & Sign In
          </Button>

          <div className="flex items-center justify-between gap-2 pt-1">
            <Button
              type="button"
              variant="ghost"
              size="sm"
              disabled={isSubmitting}
              onClick={() => {
                setStep('phone');
                setOtp('');
                setServerError(null);
              }}
            >
              Change Number
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={isSubmitting || cooldown > 0}
              onClick={() => void handleSendOtp()}
            >
              {cooldown > 0 ? `Resend in ${cooldown}s` : 'Resend OTP'}
            </Button>
          </div>
        </form>
      )}
    </AuthShell>
  );
}
