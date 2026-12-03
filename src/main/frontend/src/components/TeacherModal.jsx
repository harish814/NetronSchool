import React from 'react';
import { useForm } from 'react-hook-form';
import { X } from 'lucide-react';

const statusOptions = ['ACTIVE', 'INACTIVE', 'ON_LEAVE', 'RETIRED'];

export default function TeacherModal({ teacher, mode, onClose, onSubmit, loading }) {
  const { register, handleSubmit, formState: { errors } } = useForm({
    defaultValues: teacher || {
      firstName: '',
      lastName: '',
      email: '',
      dateOfBirth: '',
      phoneNumber: '',
      address: '',
      status: 'ACTIVE',
      subjects: [],
    },
  });

  const title = mode === 'create' ? 'Add Teacher' : mode === 'edit' ? 'Edit Teacher' : 'View Teacher';

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal max-w-2xl" onClick={(e) => e.stopPropagation()}>
        <div className="card-header flex items-center justify-between">
          <h2 className="text-lg font-semibold">{title}</h2>
          <button
            className="p-1.5 rounded-lg hover:bg-slate-100"
            onClick={onClose}
            disabled={loading}
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="p-6 space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div className="form-group">
              <label htmlFor="firstName" className="form-label">First Name *</label>
              <input
                id="firstName"
                type="text"
                className="form-input"
                {...register('firstName', { required: 'First name is required' })}
                disabled={mode === 'view'}
              />
              {errors.firstName && <p className="form-error">{errors.firstName.message}</p>}
            </div>

            <div className="form-group">
              <label htmlFor="lastName" className="form-label">Last Name *</label>
              <input
                id="lastName"
                type="text"
                className="form-input"
                {...register('lastName', { required: 'Last name is required' })}
                disabled={mode === 'view'}
              />
              {errors.lastName && <p className="form-error">{errors.lastName.message}</p>}
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="email" className="form-label">Email *</label>
            <input
              id="email"
              type="email"
              className="form-input"
              {...register('email', { 
                required: 'Email is required',
                pattern: { value: /^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$/i, message: 'Invalid email' }
              })}
              disabled={mode === 'view'}
            />
            {errors.email && <p className="form-error">{errors.email.message}</p>}
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="form-group">
              <label htmlFor="dateOfBirth" className="form-label">Date of Birth *</label>
              <input
                id="dateOfBirth"
                type="date"
                className="form-input"
                {...register('dateOfBirth', { required: 'Date of birth is required' })}
                disabled={mode === 'view'}
              />
              {errors.dateOfBirth && <p className="form-error">{errors.dateOfBirth.message}</p>}
            </div>

            <div className="form-group">
              <label htmlFor="phoneNumber" className="form-label">Phone Number</label>
              <input
                id="phoneNumber"
                type="tel"
                className="form-input"
                {...register('phoneNumber')}
                disabled={mode === 'view'}
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="address" className="form-label">Address</label>
            <textarea
              id="address"
              rows={3}
              className="form-input"
              {...register('address')}
              disabled={mode === 'view'}
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="form-group">
              <label htmlFor="status" className="form-label">Status *</label>
              <select
                id="status"
                className="form-input"
                {...register('status', { required: 'Status is required' })}
                disabled={mode === 'view'}
              >
                {statusOptions.map((status) => (
                  <option key={status} value={status}>{status}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="subjects" className="form-label">Subjects (comma separated)</label>
              <input
                id="subjects"
                type="text"
                className="form-input"
                placeholder="Mathematics, Physics"
                {...register('subjects')}
                disabled={mode === 'view'}
              />
            </div>
          </div>

          {mode !== 'view' && (
            <div className="flex justify-end gap-3 pt-4 border-t border-slate-200">
              <button type="button" className="btn btn-secondary" onClick={onClose} disabled={loading}>
                Cancel
              </button>
              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? 'Saving...' : mode === 'create' ? 'Create Teacher' : 'Update Teacher'}
              </button>
            </div>
          )}
        </form>
      </div>
    </div>
  );
}
