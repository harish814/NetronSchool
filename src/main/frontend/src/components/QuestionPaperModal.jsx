import React from 'react';
import { useForm } from 'react-hook-form';
import { X } from 'lucide-react';

const statusOptions = ['DRAFT', 'UNDER_REVIEW', 'APPROVED', 'PUBLISHED', 'ARCHIVED', 'EXPIRED'];
const typeOptions = ['EXAM', 'QUIZ', 'ASSIGNMENT', 'PRACTICE', 'MOCK_TEST', 'SURVEY', 'ENTRANCE'];

export default function QuestionPaperModal({ paper, mode, onClose, onSubmit, loading }) {
  const { register, handleSubmit, formState: { errors } } = useForm({
    defaultValues: paper || {
      title: '', description: '', subject: '', type: 'EXAM', durationMinutes: 60,
      negativeMarkingEnabled: false, shuffleQuestions: false, shuffleOptions: false,
      allowReview: true, maxAttempts: 1, instructions: '', status: 'DRAFT',
    },
  });

  const title = mode === 'create' ? 'Create Question Paper' : mode === 'edit' ? 'Edit Question Paper' : 'View Question Paper';

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal max-w-2xl" onClick={(e) => e.stopPropagation()}>
        <div className="card-header flex items-center justify-between">
          <h2 className="text-lg font-semibold">{title}</h2>
          <button className="p-1.5 rounded-lg hover:bg-slate-100" onClick={onClose} disabled={loading}><X className="w-5 h-5" /></button>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="p-6 space-y-4">
          <div className="form-group">
            <label htmlFor="title" className="form-label">Title *</label>
            <input id="title" type="text" className="form-input" {...register('title', { required: 'Title is required' })} disabled={mode === 'view'} />
            {errors.title && <p className="form-error">{errors.title.message}</p>}
          </div>

          <div className="form-group">
            <label htmlFor="description" className="form-label">Description</label>
            <textarea id="description" rows={3} className="form-input" {...register('description')} disabled={mode === 'view'} />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="form-group">
              <label htmlFor="subject" className="form-label">Subject *</label>
              <input id="subject" type="text" className="form-input" {...register('subject', { required: 'Subject is required' })} disabled={mode === 'view'} />
              {errors.subject && <p className="form-error">{errors.subject.message}</p>}
            </div>

            <div className="form-group">
              <label htmlFor="type" className="form-label">Type *</label>
              <select id="type" className="form-input" {...register('type', { required: 'Type is required' })} disabled={mode === 'view'}>
                {typeOptions.map(t => <option key={t} value={t}>{t}</option>)}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="form-group">
              <label htmlFor="durationMinutes" className="form-label">Duration (minutes) *</label>
              <input id="durationMinutes" type="number" className="form-input" {...register('durationMinutes', { required: 'Duration is required', min: 1 })} disabled={mode === 'view'} />
              {errors.durationMinutes && <p className="form-error">{errors.durationMinutes.message}</p>}
            </div>

            <div className="form-group">
              <label htmlFor="status" className="form-label">Status *</label>
              <select id="status" className="form-input" {...register('status', { required: 'Status is required' })} disabled={mode === 'view'}>
                {statusOptions.map(s => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="instructions" className="form-label">Instructions</label>
            <textarea id="instructions" rows={3} className="form-input" {...register('instructions')} disabled={mode === 'view'} />
          </div>

          <div className="grid grid-cols-3 gap-4">
            <label className="flex items-center gap-2">
              <input type="checkbox" className="w-4 h-4 rounded border-slate-300" {...register('negativeMarkingEnabled')} disabled={mode === 'view'} />
              <span className="text-sm">Negative Marking</span>
            </label>
            <label className="flex items-center gap-2">
              <input type="checkbox" className="w-4 h-4 rounded border-slate-300" {...register('shuffleQuestions')} disabled={mode === 'view'} />
              <span className="text-sm">Shuffle Questions</span>
            </label>
            <label className="flex items-center gap-2">
              <input type="checkbox" className="w-4 h-4 rounded border-slate-300" {...register('shuffleOptions')} disabled={mode === 'view'} />
              <span className="text-sm">Shuffle Options</span>
            </label>
          </div>

          {mode !== 'view' && (
            <div className="flex justify-end gap-3 pt-4 border-t border-slate-200">
              <button type="button" className="btn btn-secondary" onClick={onClose} disabled={loading}>Cancel</button>
              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? 'Saving...' : mode === 'create' ? 'Create Paper' : 'Update Paper'}
              </button>
            </div>
          )}
        </form>
      </div>
    </div>
  );
}
