import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';
import { Plus, Search, Edit, Trash2, Eye } from 'lucide-react';
import TeacherModal from '../components/TeacherModal';

const statusOptions = ['ACTIVE', 'INACTIVE', 'ON_LEAVE', 'RETIRED'];

export default function TeachersPage() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [selectedTeacher, setSelectedTeacher] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState('create');

  const { data, isLoading, error } = useQuery({
    queryKey: ['teachers', { search, statusFilter, page, size }],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (search) params.append('name', search);
      if (statusFilter) params.append('status', statusFilter);
      params.append('page', page);
      params.append('size', size);
      params.append('sort', 'lastName,asc');
      const response = await api.get(`/teachers?${params.toString()}`);
      return response.data;
    },
  });

  const createMutation = useMutation({
    mutationFn: (teacher) => api.post('/teachers', teacher),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['teachers'] });
      setModalOpen(false);
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }) => api.put(`/teachers/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['teachers'] });
      setModalOpen(false);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => api.delete(`/teachers/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['teachers'] });
    },
  });

  const handleSubmit = (teacherData) => {
    if (modalMode === 'create') {
      createMutation.mutate(teacherData);
    } else if (selectedTeacher) {
      updateMutation.mutate({ id: selectedTeacher.id, data: teacherData });
    }
  };

  const handleEdit = (teacher) => {
    setSelectedTeacher(teacher);
    setModalMode('edit');
    setModalOpen(true);
  };

  const handleDelete = (id) => {
    if (window.confirm('Are you sure you want to delete this teacher?')) {
      deleteMutation.mutate(id);
    }
  };

  const handleView = (teacher) => {
    setSelectedTeacher(teacher);
    setModalMode('view');
    setModalOpen(true);
  };

  const handleCreate = () => {
    setSelectedTeacher(null);
    setModalMode('create');
    setModalOpen(true);
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="spinner" style={{ width: 40, height: 40 }} />
      </div>
    );
  }

  if (error) {
    return <div className="alert alert-error">Failed to load teachers.</div>;
  }

  const teachers = data?.content || [];
  const totalPages = data?.totalPages || 0;
  const totalElements = data?.totalElements || 0;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Teachers</h1>
          <p className="page-subtitle">Manage teacher records and assignments</p>
        </div>
        <button className="btn btn-primary" onClick={handleCreate}>
          <Plus className="w-4 h-4" />
          Add Teacher
        </button>
      </div>

      <div className="card mb-6">
        <div className="card-body">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400" />
              <input
                type="text"
                placeholder="Search by name..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                className="form-input pl-10"
              />
            </div>
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
              className="form-input w-full sm:w-48"
            >
              <option value="">All Statuses</option>
              {statusOptions.map((status) => (
                <option key={status} value={status}>{status}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="table-container">
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Subjects</th>
                <th>Status</th>
                <th>Hire Date</th>
                <th className="w-32">Actions</th>
              </tr>
            </thead>
            <tbody>
              {teachers.length === 0 ? (
                <tr>
                  <td colSpan={7} className="py-12 text-center text-slate-500">No teachers found</td>
                </tr>
              ) : (
                teachers.map((teacher) => (
                  <tr key={teacher.id}>
                    <td className="font-medium">{teacher.firstName} {teacher.lastName}</td>
                    <td>{teacher.email}</td>
                    <td>{teacher.phoneNumber || '-'}</td>
                    <td>
                      {teacher.subjects && teacher.subjects.length > 0 ? (
                        <span className="text-sm">{teacher.subjects.join(', ')}</span>
                      ) : (
                        <span className="text-slate-400">-</span>
                      )}
                    </td>
                    <td>
                      <span className={`badge badge-${teacher.status.toLowerCase() === 'active' ? 'success' : 'secondary'}`}>
                        {teacher.status}
                      </span>
                    </td>
                    <td>{teacher.hireDate ? new Date(teacher.hireDate).toLocaleDateString() : '-'}</td>
                    <td>
                      <div className="flex items-center gap-2">
                        <button
                          className="p-1.5 rounded-lg hover:bg-slate-100"
                          onClick={() => handleView(teacher)}
                        >
                          <Eye className="w-4 h-4" />
                        </button>
                        <button
                          className="p-1.5 rounded-lg hover:bg-slate-100"
                          onClick={() => handleEdit(teacher)}
                        >
                          <Edit className="w-4 h-4" />
                        </button>
                        <button
                          className="p-1.5 rounded-lg hover:bg-slate-100 hover:text-red-600"
                          onClick={() => handleDelete(teacher.id)}
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {totalPages > 1 && (
          <div className="card-footer flex items-center justify-between">
            <p className="text-sm text-slate-500">
              Showing {page * size + 1} to {Math.min((page + 1) * size, totalElements)} of {totalElements} teachers
            </p>
            <div className="flex items-center gap-2">
              <button
                className="btn btn-secondary btn-sm"
                onClick={() => setPage(page - 1)}
                disabled={page === 0}
              >
                Previous
              </button>
              <button
                className="btn btn-secondary btn-sm"
                onClick={() => setPage(page + 1)}
                disabled={page >= totalPages - 1}
              >
                Next
              </button>
            </div>
          </div>
        )}
      </div>

      {modalOpen && (
        <TeacherModal
          teacher={selectedTeacher}
          mode={modalMode}
          onClose={() => setModalOpen(false)}
          onSubmit={handleSubmit}
          loading={createMutation.isPending || updateMutation.isPending}
        />
      )}
    </div>
  );
}
