import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import api from '../services/api';
import { Plus, Search, Edit, Trash2, MoreVertical, Eye } from 'lucide-react';
import StudentModal from '../components/StudentModal';

const statusOptions = ['ACTIVE', 'INACTIVE', 'GRADUATED', 'TRANSFERRED'];

export default function StudentsPage() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [sort, setSort] = useState('lastName,asc');
  const [selectedStudent, setSelectedStudent] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState('create');

  const { data, isLoading, error } = useQuery({
    queryKey: ['students', { search, statusFilter, page, size, sort }],
    queryFn: async () => {
      const params = new URLSearchParams();
      if (search) params.append('name', search);
      if (statusFilter) params.append('status', statusFilter);
      params.append('page', page);
      params.append('size', size);
      params.append('sort', sort);
      const response = await api.get(`/students?${params.toString()}`);
      return response.data;
    },
  });

  const createMutation = useMutation({
    mutationFn: (student) => api.post('/students', student),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['students'] });
      setModalOpen(false);
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }) => api.put(`/students/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['students'] });
      setModalOpen(false);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => api.delete(`/students/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['students'] });
    },
  });

  const handleSubmit = (studentData) => {
    if (modalMode === 'create') {
      createMutation.mutate(studentData);
    } else if (selectedStudent) {
      updateMutation.mutate({ id: selectedStudent.id, data: studentData });
    }
  };

  const handleEdit = (student) => {
    setSelectedStudent(student);
    setModalMode('edit');
    setModalOpen(true);
  };

  const handleDelete = (id) => {
    if (window.confirm('Are you sure you want to delete this student?')) {
      deleteMutation.mutate(id);
    }
  };

  const handleView = (student) => {
    setSelectedStudent(student);
    setModalMode('view');
    setModalOpen(true);
  };

  const handleCreate = () => {
    setSelectedStudent(null);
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
    return (
      <div className="alert alert-error">
        Failed to load students. Please try again later.
      </div>
    );
  }

  const students = data?.content || [];
  const totalPages = data?.totalPages || 0;
  const totalElements = data?.totalElements || 0;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Students</h1>
          <p className="page-subtitle">Manage student records and enrollment</p>
        </div>
        <button className="btn btn-primary" onClick={handleCreate}>
          <Plus className="w-4 h-4" />
          Add Student
        </button>
      </div>

      {/* Filters */}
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

      {/* Table */}
      <div className="card">
        <div className="table-container">
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Status</th>
                <th>Enrollment Date</th>
                <th className="w-32">Actions</th>
              </tr>
            </thead>
            <tbody>
              {students.length === 0 ? (
                <tr>
                  <td colSpan={6} className="py-12 text-center text-slate-500">
                    No students found
                  </td>
                </tr>
              ) : (
                students.map((student) => (
                  <tr key={student.id}>
                    <td className="font-medium">{student.firstName} {student.lastName}</td>
                    <td>{student.email}</td>
                    <td>{student.phoneNumber || '-'}</td>
                    <td>
                      <span className={`badge badge-${student.status.toLowerCase() === 'active' ? 'success' : student.status.toLowerCase() === 'inactive' ? 'secondary' : 'warning'}`}>
                        {student.status}
                      </span>
                    </td>
                    <td>{student.enrollmentDate ? new Date(student.enrollmentDate).toLocaleDateString() : '-'}</td>
                    <td>
                      <div className="flex items-center gap-2">
                        <button
                          className="p-1.5 rounded-lg hover:bg-slate-100 text-slate-500 hover:text-slate-700"
                          onClick={() => handleView(student)}
                          aria-label="View student"
                        >
                          <Eye className="w-4 h-4" />
                        </button>
                        <button
                          className="p-1.5 rounded-lg hover:bg-slate-100 text-slate-500 hover:text-slate-700"
                          onClick={() => handleEdit(student)}
                          aria-label="Edit student"
                        >
                          <Edit className="w-4 h-4" />
                        </button>
                        <button
                          className="p-1.5 rounded-lg hover:bg-slate-100 text-slate-500 hover:text-red-600"
                          onClick={() => handleDelete(student.id)}
                          aria-label="Delete student"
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

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="card-footer flex items-center justify-between">
            <p className="text-sm text-slate-500">
              Showing {page * size + 1} to {Math.min((page + 1) * size, totalElements)} of {totalElements} students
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

      {/* Modal */}
      {modalOpen && (
        <StudentModal
          student={selectedStudent}
          mode={modalMode}
          onClose={() => setModalOpen(false)}
          onSubmit={handleSubmit}
          loading={createMutation.isPending || updateMutation.isPending}
        />
      )}
    </div>
  );
}
