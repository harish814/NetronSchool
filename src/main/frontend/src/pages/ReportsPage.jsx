import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import api from '../services/api';
import { Users, GraduationCap, BookOpen, TrendingUp, Download, Calendar, Filter } from 'lucide-react';

export default function ReportsPage() {
  const [reportType, setReportType] = useState('dashboard');
  const [dateRange, setDateRange] = useState({ start: '', end: '' });
  const [classId, setClassId] = useState('');
  const [studentId, setStudentId] = useState('');

  const { data: dashboard, isLoading } = useQuery({
    queryKey: ['dashboardReport'],
    queryFn: async () => {
      const response = await api.get('/reports/dashboard');
      return response.data;
    },
  });

  const reportTypes = [
    { id: 'dashboard', name: 'Dashboard Overview', icon: TrendingUp },
    { id: 'student-academic', name: 'Student Academic Report', icon: Users },
    { id: 'class-summary', name: 'Class Summary', icon: BookOpen },
    { id: 'gradebook', name: 'Gradebook', icon: GraduationCap },
    { id: 'attendance', name: 'Attendance Summary', icon: Calendar },
    { id: 'enrollment-trends', name: 'Enrollment Trends', icon: TrendingUp },
  ];

  if (isLoading) {
    return <div className="flex items-center justify-center h-64"><div className="spinner" style={{ width: 40, height: 40 }} /></div>;
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Reports &amp; Analytics</h1>
          <p className="page-subtitle">Generate and view various school reports</p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-6 mb-6">
        {/* Report Types Sidebar */}
        <div className="lg:col-span-1">
          <div className="card">
            <div className="card-header">
              <h2 className="text-lg font-semibold">Report Types</h2>
            </div>
            <div className="card-body p-0">
              <nav className="space-y-1 p-2">
                {reportTypes.map((report) => (
                  <button
                    key={report.id}
                    onClick={() => setReportType(report.id)}
                    className={`w-full text-left px-3 py-2.5 rounded-lg text-sm font-medium transition-colors flex items-center gap-3 ${
                      reportType === report.id
                        ? 'bg-blue-50 text-blue-700'
                        : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                    }`}
                  >
                    <report.icon className="w-5 h-5" />
                    {report.name}
                  </button>
                ))}
              </nav>
            </div>
          </div>
        </div>

        {/* Report Content */}
        <div className="lg:col-span-3">
          <div className="card">
            <div className="card-header">
              <h2 className="text-lg font-semibold">
                {reportTypes.find(r => r.id === reportType)?.name}
              </h2>
            </div>
            <div className="card-body">
              {reportType === 'dashboard' && <DashboardReport data={dashboard} />}
              {reportType === 'student-academic' && <StudentAcademicReport />}
              {reportType === 'class-summary' && <ClassSummaryReport />}
              {reportType === 'gradebook' && <GradebookReport />}
              {reportType === 'attendance' && <AttendanceReport />}
              {reportType === 'enrollment-trends' && <EnrollmentTrendsReport />}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

function DashboardReport({ data }) {
  if (!data) return <div className="text-center py-8 text-slate-500">Loading dashboard...</div>;

  return (
    <div className="space-y-6">
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-card-header">
            <h3 className="stat-card-title">Total Students</h3>
            <div className="p-2 rounded-lg bg-blue-100 text-blue-600"><Users className="w-5 h-5" /></div>
          </div>
          <p className="stat-card-value">{data.totalStudents?.toLocaleString() || 0}</p>
        </div>
        <div className="stat-card">
          <div className="stat-card-header">
            <h3 className="stat-card-title">Total Teachers</h3>
            <div className="p-2 rounded-lg bg-green-100 text-green-600"><GraduationCap className="w-5 h-5" /></div>
          </div>
          <p className="stat-card-value">{data.totalTeachers?.toLocaleString() || 0}</p>
        </div>
        <div className="stat-card">
          <div className="stat-card-header">
            <h3 className="stat-card-title">Total Classes</h3>
            <div className="p-2 rounded-lg bg-purple-100 text-purple-600"><BookOpen className="w-5 h-5" /></div>
          </div>
          <p className="stat-card-value">{data.totalClasses?.toLocaleString() || 0}</p>
        </div>
        <div className="stat-card">
          <div className="stat-card-header">
            <h3 className="stat-card-title">Active Enrollments</h3>
            <div className="p-2 rounded-lg bg-orange-100 text-orange-600"><TrendingUp className="w-5 h-5" /></div>
          </div>
          <p className="stat-card-value">{data.activeEnrollments?.toLocaleString() || 0}</p>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="card">
          <div className="card-header"><h3 className="font-semibold">Students by Status</h3></div>
          <div className="card-body space-y-3">
            {data.studentsByStatus && Object.entries(data.studentsByStatus).map(([status, count]) => (
              <div key={status} className="flex justify-between">
                <span className={`badge badge-${status.toLowerCase() === 'active' ? 'success' : 'secondary'}`}>{status}</span>
                <span className="font-medium">{count}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="font-semibold">Teachers by Status</h3></div>
          <div className="card-body space-y-3">
            {data.teachersByStatus && Object.entries(data.teachersByStatus).map(([status, count]) => (
              <div key={status} className="flex justify-between">
                <span className={`badge badge-${status.toLowerCase() === 'active' ? 'success' : 'secondary'}`}>{status}</span>
                <span className="font-medium">{count}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="font-semibold">Classes by Status</h3></div>
          <div className="card-body space-y-3">
            {data.classesByStatus && Object.entries(data.classesByStatus).map(([status, count]) => (
              <div key={status} className="flex justify-between">
                <span className={`badge badge-${status.toLowerCase() === 'active' ? 'success' : 'secondary'}`}>{status}</span>
                <span className="font-medium">{count}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

function StudentAcademicReport() {
  return <div className="text-center py-12"><Users className="w-12 h-12 text-slate-300 mx-auto mb-4"/><h3 className="text-lg font-medium text-slate-900 mb-2">Student Academic Report</h3><p className="text-slate-500">Select a student to view their academic performance report</p></div>;
}

function ClassSummaryReport() {
  return <div className="text-center py-12"><BookOpen className="w-12 h-12 text-slate-300 mx-auto mb-4"/><h3 className="text-lg font-medium text-slate-900 mb-2">Class Summary Report</h3><p className="text-slate-500">Select a class to view summary statistics and performance</p></div>;
}

function GradebookReport() {
  return <div className="text-center py-12"><GraduationCap className="w-12 h-12 text-slate-300 mx-auto mb-4"/><h3 className="text-lg font-medium text-slate-900 mb-2">Gradebook Report</h3><p className="text-slate-500">Select a class to view the complete gradebook</p></div>;
}

function AttendanceReport() {
  return <div className="text-center py-12"><Calendar className="w-12 h-12 text-slate-300 mx-auto mb-4"/><h3 className="text-lg font-medium text-slate-900 mb-2">Attendance Summary</h3><p className="text-slate-500">View attendance reports for classes and students</p></div>;
}

function EnrollmentTrendsReport() {
  return <div className="text-center py-12"><TrendingUp className="w-12 h-12 text-slate-300 mx-auto mb-4"/><h3 className="text-lg font-medium text-slate-900 mb-2">Enrollment Trends</h3><p className="text-slate-500">View enrollment trends by grade level and month</p></div>;
}
