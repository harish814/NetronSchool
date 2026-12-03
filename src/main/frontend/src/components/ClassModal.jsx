import React from 'react';
import { useForm } from 'react-hook-form';
import { X } from 'lucide-react';

const statusOptions = ['ACTIVE', 'INACTIVE', 'COMPLETED', 'CANCELLED'];

export default function ClassModal({ clazz, mode, onClose, onSubmit, loading }) {
  const { register, handleSubmit, formState: { errors } } = useForm({
    defaultValues: clazz || {
      className: '',
      description: '',
      gradeLevel: '',
      academicYear: '',
      maxStudents: 30,
      status: 'ACTIVE',
    },
  });

  const title = mode === 'create' ? 'Add Class' : mode === 'edit' ? 'Edit Class' : 'View Class';

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="card-header flex items-center justify-between">
          <h2 className="text-lg font-semibold">{title}</h2>
          <button className="p-1.5 rounded-lg hover:bg-slate-100" onClick={onClose} disabled={loading}><X className="w-5 h-5" /></button>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="p-6 space-y-4">
          <div className="form-group">
            <label htmlFor="className" className="form-label">Class Name *</label>
            <input id="className" type="text" className="form-input" {...register('className', { required: 'Class name is required' })} disabled={mode === 'view'} />
            {errors.className && <p className="form-error">{errors.className.message}</p>}
          </div>

          <div className="form-group">
            <label htmlFor="description" className="form-label">Description</label>
            <textarea id="description" rows={3} className="form-input" {...register('description')} disabled={mode === 'view'} />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="form-group">
              <label htmlFor="gradeLevel" className="form-label">Grade Level *</label>
              <input id="gradeLevel" type="number" className="form-input" {...register('gradeLevel', { required: 'Grade level is required', min: 0, max: 12 })} disabled={mode === 'view'} />
              {errors.gradeLevel && <p className="form-error">{errors.gradeLevel.message}</p>}
            </div>

            <div className="form-group">
              <label htmlFor="academicYear" className="form-label">Academic Year *</label>
              <input id="academicYear" type="text" className="form-input" placeholder="2023-2024" {...register('academicYear', { required: 'Academic year is required' })} disabled={mode === 'view'} />
              {errors.academicYear && <p className="form-error">{errors.academicYear.message}</p>}
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="form-group">
              <label htmlFor="maxStudents" className="form-label">Max Students</label>
              <input id="maxStudents" type="number" className="form-input" {...register('maxStudents', { min: 1, max: 100 })} disabled={mode === 'view'} />
            </div>

            <div className="form-group">
              <label htmlFor="status" className="form-label">Status *</label>
              <select id="status" className="form-input" {...register('status', { required: 'Status is required' })} disabled={mode === 'view'}>
                {statusOptions.map((status) => <option key={status} value={status}>{status}</option>)}
              </select>
            </div>
          </div>

          {mode !== 'view' && (
            <div className="flex justify-end gap-3 pt-4 border-t border-slate-200">
              <button type="button" className="btn btn-secondary" onClick={onClose} disabled={loading}>Cancel</button>
              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? 'Saving...' : mode === 'create' ? 'Create Class' : 'Update Class'}
              </button>
            </div>
          )}
        </form>
      </div>
    </div>
  );
}
