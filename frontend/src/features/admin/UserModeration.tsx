import React, { useState, useMemo } from 'react';
import { ShieldAlert, Eye, Trash2, Search } from 'lucide-react';
import type { AdminUser } from '../../api/admin';
import Pagination from '../../components/ui/Pagination';

interface UserModerationProps {
  users: AdminUser[];
  loading: boolean;
  onViewProfile: (userId: number) => void;
  onDeleteUser: (userId: number) => void;
  loadingProfile: boolean;
}

export default function UserModeration({
  users,
  loading,
  onViewProfile,
  onDeleteUser,
  loadingProfile,
}: UserModerationProps) {
  const [searchQuery, setSearchQuery] = useState('');
  const [roleFilter, setRoleFilter] = useState('ALL');
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 10;

  const filteredUsers = useMemo(() => {
    return users.filter((u) => {
      const nameMatch = (u.name || '').toLowerCase().includes(searchQuery.toLowerCase());
      const emailMatch = (u.email || '').toLowerCase().includes(searchQuery.toLowerCase());
      const matchesSearch = nameMatch || emailMatch;
      const matchesRole = roleFilter === 'ALL' || u.role === roleFilter;
      return matchesSearch && matchesRole;
    });
  }, [users, searchQuery, roleFilter]);

  React.useEffect(() => {
    setCurrentPage(1);
  }, [filteredUsers.length]);

  const totalPages = Math.max(1, Math.ceil(filteredUsers.length / itemsPerPage));
  const startIndex = (currentPage - 1) * itemsPerPage;
  const endIndex = Math.min(startIndex + itemsPerPage, filteredUsers.length);
  const paginatedUsers = filteredUsers.slice(startIndex, endIndex);

  return (
    <section className="glass-panel p-6 rounded-3xl text-left space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-2">
          <ShieldAlert className="w-5 h-5 text-indigo-400" />
          <h3 className="font-extrabold text-gray-900 text-lg">User Moderation & Account Lists</h3>
        </div>
        
        {/* Search & Filter Controls */}
        <div className="flex flex-col sm:flex-row items-center gap-3 w-full sm:w-auto text-xs">
          {/* Search Input */}
          <div className="relative w-full sm:w-64">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search by email or name..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="input-field pl-9 pr-4 py-2 text-xs"
            />
          </div>

          {/* Role Filter Dropdown */}
          <select
            value={roleFilter}
            onChange={(e) => setRoleFilter(e.target.value)}
            className="input-field py-2 px-3 text-xs w-full sm:w-40 bg-white border border-slate-200 rounded-lg cursor-pointer"
          >
            <option value="ALL">All Roles</option>
            <option value="CANDIDATE">Candidates</option>
            <option value="RECRUITER">Recruiters</option>
            <option value="ADMINISTRATOR">Administrators</option>
          </select>
        </div>
      </div>

      <div className="overflow-x-auto rounded-2xl border border-slate-900">
        <table className="w-full text-left border-collapse text-xs">
          <thead>
            <tr className="bg-slate-950/80 border-b border-slate-900 text-slate-400 uppercase font-extrabold tracking-wider">
              <th className="p-4">Account ID</th>
              <th className="p-4">Name</th>
              <th className="p-4">Email Address</th>
              <th className="p-4">System Role</th>
              <th className="p-4">Registration Date</th>
              <th className="p-4 text-center">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-900">
            {paginatedUsers.map((u: AdminUser) => (
              <tr key={u.id} className="hover:bg-slate-900/10 transition">
                <td className="p-4 text-slate-500 font-mono font-bold">#{u.id}</td>
                <td className="p-4 text-gray-900 text-sm font-semibold">{u.name}</td>
                <td className="p-4 text-gray-900 text-sm font-semibold">{u.email}</td>
                <td className="p-4">
                  <span className={`inline-block px-2 py-0.5 rounded text-[10px] font-bold border uppercase ${
                    u.role === 'ADMINISTRATOR' ? 'bg-rose-500/10 text-rose-300 border-rose-500/20' :
                    u.role === 'RECRUITER' ? 'bg-teal-500/10 text-teal-300 border-teal-500/20' :
                    'bg-indigo-500/10 text-indigo-300 border-indigo-500/20'
                  }`}>
                    {u.role}
                  </span>
                </td>
                <td className="p-4 text-slate-500">
                  {new Date(u.createdAt).toLocaleDateString()} at {new Date(u.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                </td>
                <td className="p-4 text-center">
                  <div className="flex items-center justify-center gap-2">
                    {u.role !== 'ADMINISTRATOR' && (
                      <button
                        onClick={() => onViewProfile(u.id)}
                        disabled={loadingProfile}
                        className="px-3 py-1.5 bg-indigo-500/15 hover:bg-indigo-600 text-indigo-300 hover:text-white rounded-lg transition font-bold flex items-center gap-1 cursor-pointer border-0"
                      >
                        <Eye className="w-3.5 h-3.5" /> View
                      </button>
                    )}
                    {u.role !== 'ADMINISTRATOR' ? (
                      <button
                        onClick={() => onDeleteUser(u.id)}
                        className="p-1.5 bg-rose-950/20 text-rose-400 hover:text-white hover:bg-rose-600 border border-rose-500/15 hover:border-rose-600 rounded-lg transition flex items-center justify-center gap-1.5 cursor-pointer"
                        title="Delete account permanently"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                        <span className="text-[10px] font-bold">Delete</span>
                      </button>
                    ) : (
                      <span className="text-slate-600 italic">Protected</span>
                    )}
                  </div>
                </td>
              </tr>
            ))}
            {loading && (
              <tr>
                <td colSpan={5} className="p-8 text-center text-slate-500">
                  <span className="w-5 h-5 border-2 border-indigo-500/20 border-t-indigo-500 rounded-full animate-spin inline-block mr-2 align-middle"></span>
                  Loading user records...
                </td>
              </tr>
            )}
            {filteredUsers.length === 0 && !loading && (
              <tr>
                <td colSpan={5} className="p-8 text-center text-slate-500 italic">
                  No registered user records found.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {/* Pagination Controls */}
      <Pagination
        currentPage={currentPage}
        totalPages={totalPages}
        startIndex={startIndex}
        endIndex={endIndex}
        totalItems={filteredUsers.length}
        itemsLabel="users"
        onPageChange={setCurrentPage}
        loading={loading}
      />
    </section>
  );
}
