import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { Users, GraduationCap, BookOpen, FileText, DollarSign, TrendingUp, TrendingDown } from 'lucide-react';

const statCards = [
  { name: 'Total Students', key: 'totalStudents', icon: Users, color: 'bg-blue-100 text-blue-600' },
  { name: 'Total Teachers', key: 'totalTeachers', icon: GraduationCap, color: 'bg-green-100 text-green-600' },
  { name: 'Total Classes', key: 'totalClasses', icon: BookOpen, color: 'bg-purple-100 text-purple-600' },
  { name: 'Active Enrollments', key: 'activeEnrollments', icon: FileText, color: 'bg-orange-100 text-orange-600' },
];

export default function DashboardPage() {
  const { data: report, isLoading, error } = useQuery({
    queryKey: ['dashboard'],
    queryFn: async () => {
      const response = await api.get('/reports/dashboard');
      return response.data;
    },
  });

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
        Failed to load dashboard data. Please try again later.
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Overview of your school management system</p>
        </div>
      </div>

      <div className="stats-grid">
        {statCards.map((stat) => (
          <div key={stat.key} className="stat-card">
            <div className="stat-card-header">
              <h3 className="stat-card-title">{stat.name}</h3>
              <div className={`p-2 rounded-lg ${stat.color}`}>
                <stat.icon className="w-5 h-5" />
              </div>
            </div>
            <p className="stat-card-value">{report?.[stat.key] || 0}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Students by Status */}
        <div className="card">
          <div className="card-header">
            <h2 className="text-lg font-semibold text-slate-900">Students by Status</h2>
          </div>
          <div className="card-body">
            <div className="space-y-3">
              {report?.studentsByStatus && Object.entries(report.studentsByStatus).map(([status, count]) => (
                <div key={status} className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <span className={`badge badge-${status.toLowerCase() === 'active' ? 'success' : status.toLowerCase() === 'inactive' ? 'secondary' : 'warning'}`}>
                      {status}
                    </span>
                  </div>
                  <span className="text-lg font-semibold text-slate-900">{count}</span>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Teachers by Status */}
        <div className="card">
          <div className="card-header">
            <h2 className="text-lg font-semibold text-slate-900">Teachers by Status</h2>
          </div>
          <div className="card-body">
            <div className="space-y-3">
              {report?.teachersByStatus && Object.entries(report.teachersByStatus).map(([status, count]) => (
                <div key={status} className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <span className={`badge badge-${status.toLowerCase() === 'active' ? 'success' : 'secondary'}`}>
                      {status}
                    </span>
                  </div>
                  <span className="text-lg font-semibold text-slate-900">{count}</span>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Classes by Status */}
        <div className="card">
          <div className="card-header">
            <h2 className="text-lg font-semibold text-slate-900">Classes by Status</h2>
          </div>
          <div className="card-body">
            <div className="space-y-3">
              {report?.classesByStatus && Object.entries(report.classesByStatus).map(([status, count]) => (
                <div key={status} className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <span className={`badge badge-${status.toLowerCase() === 'active' ? 'success' : 'secondary'}`}>
                      {status}
                    </span>
                  </div>
                  <span className="text-lg font-semibold text-slate-900">{count}</span>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* Quick Actions */}
        <div className="card">
          <div className="card-header">
            <h2 className="text-lg font-semibold text-slate-900">Quick Actions</h2>
          </div>
          <div className="card-body">
            <div className="grid grid-cols-2 gap-3">
              <Link to="/students" className="btn btn-secondary h-20 flex flex-col items-center justify-center gap-2">
                <Users className="w-6 h-6" />
                <span>Manage Students</span>
              </Link>
              <Link to="/teachers" className="btn btn-secondary h-20 flex flex-col items-center justify-center gap-2">
                <GraduationCap className="w-6 h-6" />
                <span>Manage Teachers</span>
              </Link>
              <Link to="/classes" className="btn btn-secondary h-20 flex flex-col items-center justify-center gap-2">
                <BookOpen className="w-6 h-6" />
                <span>Manage Classes</span>
              </Link>
              <Link to="/question-papers" className="btn btn-secondary h-20 flex flex-col items-center justify-center gap-2">
                <FileText className="w-6 h-6" />
                <span>Question Papers</span>
              </Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
