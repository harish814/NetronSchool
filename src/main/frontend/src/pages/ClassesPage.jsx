import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';
import { Plus, Search, Edit, Trash2, Eye, Users, UserPlus, UserMinus } from 'lucide-react';
import ClassModal from '../components/ClassModal';

const statusOptions = ['ACTIVE', 'INACTIVE', 'COMPLETED', 'CANCELLED'];

export default function ClassesPage() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [selectedClass, setSelectedClass] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState('create');

  const { data, isLoading, error } = useQuery({
    queryKey: ['classes', { search, statusFilter, page, size }],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (search) params.append('name', search);
      if (statusFilter) params.append('status', statusFilter);
      params.append('page', page);
      params.append('size', size);
      params.append('sort', 'className,asc');
      const response = await api.get(`/classes?${params.toString()}`);
      return response.data;
    },
  });

  const createMutation = useMutation({
    mutationFn: (clazz) => api.post('/classes', clazz),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['classes'] });
      setModalOpen(false);
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }) => api.put(`/classes/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['classes'] });
      setModalOpen(false);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => api.delete(`/classes/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['classes'] });
    },
  });

  const handleSubmit = (classData) => {
    if (modalMode === 'create') {
      createMutation.mutate(classData);
    } else if (selectedClass) {
      updateMutation.mutate({ id: selectedClass.id, data: classData });
    }
  };

  const handleEdit = (clazz) => {
    setSelectedClass(clazz);
    setModalMode('edit');
    setModalOpen(true);
  };

  const handleDelete = (id) => {
    if (window.confirm('Are you sure you want to delete this class?')) {
      deleteMutation.mutate(id);
    }
  };

  const handleView = (clazz) => {
    setSelectedClass(clazz);
    setModalMode('view');
    setModalOpen(true);
  };

  const handleCreate = () => {
    setSelectedClass(null);
    setModalMode('create');
    setModalOpen(true);
  };

  if (isLoading) {
    return <div className="flex items-center justify-center h-64"><div className="spinner" style={{ width: 40, height: 40 }} /></div>;
  }

  if (error) return <div className="alert alert-error">Failed to load classes.</div>;

  const classes = data?.content || [];
  const totalPages = data?.totalPages || 0;
  const totalElements = data?.totalElements || 0;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Classes</h1>
          <p className="page-subtitle">Manage classes, students, and teacher assignments</p>
        </div>
        <button className="btn btn-primary" onClick={handleCreate}>
          <Plus className="w-4 h-4" />
          Add Class
        </button>
      </div>

      <div className="card mb-6">
        <div className="card-body">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-slate-400" />
              <input type="text" placeholder="Search by class name..." value={search} onChange={(e) => setSearch(e.target.value)} className="form-input pl-10" />
            </div>
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)} className="form-input w-full sm:w-48">
              <option value="">All Statuses</option>
              {statusOptions.map((status) => <option key={status} value={status}>{status}</option>)}
            </select>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="table-container">
          <table className="table">
            <thead>
              <tr>
                <th>Class Name</th>
                <th>Grade</th>
                <th>Academic Year</th>
                <th>Students</th>
                <th>Teachers</th>
                <th>Status</th>
                <th className="w-32">Actions</th>
              </tr>
            </thead>
            <tbody>
              {classes.length === 0 ? (
                <tr><td colSpan={7} className="py-12 text-center text-slate-500">No classes found</td></tr>
              ) : (
                classes.map((clazz) => (
                  <tr key={clazz.id}>
                    <td className="font-medium">{clazz.className}</td>
                    <td>{clazz.gradeLevel}</td>
                    <td>{clazz.academicYear}</td>
                    <td>
                      <span className="badge badge-primary">{clazz.students?.length || 0} / {clazz.maxStudents || 30}</span>
                    </td>
                    <td>
                      {clazz.teachers && clazz.teachers.length > 0 ? (
                        <span className="text-sm">{clazz.teachers.map(t => `${t.firstName} ${t.lastName}`).join(', ')}</span>
                      ) : <span className="text-slate-400">-</span>}
                    </td>
                    <td><span className={`badge badge-${clazz.status.toLowerCase() === 'active' ? 'success' : 'secondary'}`}>{clazz.status}</span></td>
                    <td>
                      <div className="flex items-center gap-2">
                        <button className="p-1.5 rounded-lg hover:bg-slate-100" onClick={() => handleView(clazz)}><Eye className="w-4 h-4" /></button>
                        <button className="p-1.5 rounded-lg hover:bg-slate-100" onClick={() => handleEdit(clazz)}><Edit className="w-4 h-4" /></button>
                        <button className="p-1.5 rounded-lg hover:bg-slate-100 hover:text-red-600" onClick={() => handleDelete(clazz.id)}><Trash2 className="w-4 h-4" /></button>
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
            <p className="text-sm text-slate-500">Showing {page * size + 1} to {Math.min((page + 1) * size, totalElements)} of {totalElements} classes</p>
            <div className="flex gap-2">
              <button className="btn btn-secondary btn-sm" onClick={() => setPage(page - 1)} disabled={page === 0}>Previous</button>
              <button className="btn btn-secondary btn-sm" onClick={() => setPage(page + 1)} disabled={page >= totalPages - 1}>Next</button>
            </div>
          </div>
        )}
      </div>

      {modalOpen && (
        <ClassModal
          clazz={selectedClass}
          mode={modalMode}
          onClose={() => setModalOpen(false)}
          onSubmit={handleSubmit}
          loading={createMutation.isPending || updateMutation.isPending}
        />
      )}
    </div>
  );
}
