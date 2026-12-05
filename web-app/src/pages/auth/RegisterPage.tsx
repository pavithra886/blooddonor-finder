import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Eye, EyeOff, Lock, Mail, User } from 'lucide-react';
import { AuthShell } from '../../components/auth/AuthShell';
import { Button, ErrorAlert, Input, Select, useToast } from '../../components/ui';
import { useAuth } from '../../context/AuthContext';
import type { UserRole } from '../../types';

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function RegisterPage() {
  const { registerWithEmail } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<UserRole>('Recipient');
  const [showPassword, setShowPassword] = useState(false);
  const [fieldErrors, setFieldErrors] = useState<{
    fullName?: string;
    email?: string;
    password?: string;
  }>({});
  const [serverError, setServerError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const validate = () => {
    const errors: { fullName?: string; email?: string; password?: string } = {};
    if (!fullName.trim()) {
      errors.fullName = 'Full name is required.';
    }
    const trimmedEmail = email.trim();
    if (!trimmedEmail) {
      errors.email = 'Email address is required.';
    } else if (!EMAIL_REGEX.test(trimmedEmail)) {
      errors.email = 'Please enter a valid email address.';
    }
    if (!password) {
      errors.password = 'Password is required.';
    } else if (password.length < 6) {
      errors.password = 'Password must be at least 6 characters.';
    }
    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (isSubmitting || !validate()) return;

    setIsSubmitting(true);
    setServerError(null);
    try {
      const data = await registerWithEmail({
        full_name: fullName.trim(),
        email: email.trim(),
        password,
        current_role: role,
      });
      showToast(`Account created for ${data.user.full_name}.`, 'success');
      navigate('/', { replace: true });
    } catch (err) {
      const msg =
        err instanceof Error ? err.message : 'Registration failed. Please check your details.';
      setServerError(msg);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <AuthShell
      title="Create your account"
      subtitle="Register as a Blood Recipient or Blood Donor."
      footer={
        <p>
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-[#D32F2F] hover:underline">
            Sign in
          </Link>
        </p>
      }
    >
      {serverError && <ErrorAlert title="Registration Failed" message={serverError} />}

      <form onSubmit={(e) => void handleSubmit(e)} className="space-y-4" noValidate>
        <Input
          label="Full Name"
          type="text"
          name="full_name"
          autoComplete="name"
          placeholder="Enter your full name"
          leftIcon={<User className="w-4 h-4" />}
          value={fullName}
          onChange={(e) => {
            setFullName(e.target.value);
            setFieldErrors((p) => ({ ...p, fullName: undefined }));
          }}
          error={fieldErrors.fullName}
          disabled={isSubmitting}
        />

        <Input
          label="Email Address"
          type="email"
          name="email"
          autoComplete="email"
          placeholder="you@example.com"
          leftIcon={<Mail className="w-4 h-4" />}
          value={email}
          onChange={(e) => {
            setEmail(e.target.value);
            setFieldErrors((p) => ({ ...p, email: undefined }));
          }}
          error={fieldErrors.email}
          disabled={isSubmitting}
        />

        <div className="relative">
          <Input
            label="Password"
            type={showPassword ? 'text' : 'password'}
            name="password"
            autoComplete="new-password"
            placeholder="Create a password (min. 6 characters)"
            leftIcon={<Lock className="w-4 h-4" />}
            value={password}
            onChange={(e) => {
              setPassword(e.target.value);
              setFieldErrors((p) => ({ ...p, password: undefined }));
            }}
            error={fieldErrors.password}
            disabled={isSubmitting}
            className="pr-10"
          />
          <button
            type="button"
            onClick={() => setShowPassword((s) => !s)}
            aria-label={showPassword ? 'Hide password' : 'Show password'}
            className="absolute right-3 top-[38px] text-slate-400 hover:text-slate-600 cursor-pointer"
          >
            {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
          </button>
        </div>

        <Select
          label="I want to register as"
          name="current_role"
          value={role}
          onChange={(e) => setRole(e.target.value as UserRole)}
          disabled={isSubmitting}
          options={[
            { label: 'Blood Recipient (Looking for Blood)', value: 'Recipient' },
            { label: 'Blood Donor (Ready to Donate)', value: 'Donor' },
          ]}
        />

        <Button type="submit" variant="primary" fullWidth isLoading={isSubmitting}>
          Create Account
        </Button>
      </form>
    </AuthShell>
  );
}
