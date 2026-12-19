import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Mail, MapPin, Phone } from 'lucide-react';
import { inputClass, labelClass, primaryBtnClass } from '../../components/ui/Primitives';

interface ContactForm {
  name: string;
  email: string;
  subject: string;
  message: string;
}

export function ContactPage() {
  const [submitted, setSubmitted] = useState(false);
  const { register, handleSubmit, reset, formState: { errors } } = useForm<ContactForm>();

  const onSubmit = () => {
    setSubmitted(true);
    reset();
  };

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 py-16">
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-10">
        <div className="lg:col-span-5">
          <h1 className="font-display text-3xl font-semibold text-[#1A211D]">Contact support</h1>
          <p className="mt-3 text-sm text-[#4E5A52] leading-relaxed">
            Questions about onboarding a village cooperative, verifying agricultural machinery, or integrating market transport routes? Reach out to the regional operations desk.
          </p>

          <div className="mt-8 space-y-4 text-sm text-[#1A211D]">
            <div className="flex items-start gap-3">
              <MapPin className="w-4 h-4 text-[#143D2B] mt-0.5 shrink-0" />
              <span>Regional Operations Desk, Guntur &amp; East Godavari Corridors, Andhra Pradesh</span>
            </div>
            <div className="flex items-start gap-3">
              <Mail className="w-4 h-4 text-[#143D2B] mt-0.5 shrink-0" />
              <span>support@agrisync.coop</span>
            </div>
            <div className="flex items-start gap-3">
              <Phone className="w-4 h-4 text-[#143D2B] mt-0.5 shrink-0" />
              <span>Monday – Saturday, 08:00 to 18:00 IST</span>
            </div>
          </div>
        </div>

        <div className="lg:col-span-7 bg-white border border-[#DDD9CC] rounded-lg p-6 sm:p-8">
          {submitted ? (
            <div className="py-6">
              <h2 className="font-display text-xl font-semibold text-[#143D2B]">Message noted</h2>
              <p className="mt-2 text-sm text-[#4E5A52]">
                For booking disputes or account issues, please sign in and raise a tracked complaint from your workspace so administrators can resolve it with full booking context.
              </p>
              <button
                type="button"
                onClick={() => setSubmitted(false)}
                className="mt-5 text-sm font-medium text-[#143D2B] hover:underline"
              >
                Send another inquiry
              </button>
            </div>
          ) : (
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
              <div>
                <label htmlFor="c-name" className={labelClass}>Name</label>
                <input id="c-name" className={inputClass} {...register('name', { required: 'Name is required.' })} />
                {errors.name && <p className="mt-1 text-xs text-[#9E2626]">{errors.name.message}</p>}
              </div>
              <div>
                <label htmlFor="c-email" className={labelClass}>Email</label>
                <input id="c-email" type="email" className={inputClass} {...register('email', { required: 'Email is required.' })} />
                {errors.email && <p className="mt-1 text-xs text-[#9E2626]">{errors.email.message}</p>}
              </div>
              <div>
                <label htmlFor="c-subject" className={labelClass}>Subject</label>
                <input id="c-subject" className={inputClass} {...register('subject', { required: 'Subject is required.' })} />
                {errors.subject && <p className="mt-1 text-xs text-[#9E2626]">{errors.subject.message}</p>}
              </div>
              <div>
                <label htmlFor="c-msg" className={labelClass}>Message</label>
                <textarea id="c-msg" rows={4} className={inputClass} {...register('message', { required: 'Message is required.' })} />
                {errors.message && <p className="mt-1 text-xs text-[#9E2626]">{errors.message.message}</p>}
              </div>
              <button type="submit" className={primaryBtnClass}>Submit Inquiry</button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}
