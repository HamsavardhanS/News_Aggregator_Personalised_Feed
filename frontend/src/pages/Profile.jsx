import { useState, useEffect } from 'react';
import apiClient from '../api/apiClient';
import Loader from '../components/Loader';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { User, LogOut, Edit2, Save, X, Phone, Mail, Calendar, Bell, Moon, Sun } from 'lucide-react';

import ArticleCard from '../components/ArticleCard';

const Profile = () => {
    const { user, logout } = useAuth();
    const { theme, toggleTheme } = useTheme();

    const [profile, setProfile] = useState({
        name: '',
        email: '',
        phoneNumber: '',
        dateOfBirth: '',
        preferredCategories: []
    });
    const [history, setHistory] = useState([]);
    const [isEditing, setIsEditing] = useState(false);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    // Mock Static Settings
    const [notifications, setNotifications] = useState(true);

    useEffect(() => {
        const fetchProfile = async () => {
            if (!user) return;
            try {
                // Fetch latest user data
                const response = await apiClient.get(`/users/${user.id}`);
                const data = response.data;
                setProfile({
                    name: data.name || user.username || '',
                    email: data.email || user.email || '',
                    phoneNumber: data.phoneNumber || '',
                    dateOfBirth: data.dateOfBirth || '',
                    preferredCategories: data.preferredCategories || []
                });

                // Fetch History
                const historyRes = await apiClient.get(`/users/${user.id}/reading-history/articles`);
                setHistory(historyRes.data);

            } catch (e) {
                console.error("Failed to load profile", e);
                // Fallback to auth context data if API fails
                setProfile({
                    name: user.username || '',
                    email: user.email || '',
                    phoneNumber: '',
                    dateOfBirth: '',
                    preferredCategories: []
                });
            } finally {
                setLoading(false);
            }
        };
        fetchProfile();
    }, [user]);

    const handleSave = async () => {
        setSaving(true);
        try {
            await apiClient.put(`/users/${user.id}`, {
                name: profile.name,
                phoneNumber: profile.phoneNumber,
                dateOfBirth: profile.dateOfBirth,
                preferredCategories: profile.preferredCategories
            });
            setIsEditing(false);
        } catch (e) {
            console.error("Failed to save profile", e);
            alert("Failed to save changes. Please try again.");
        } finally {
            setSaving(false);
        }
    };

    if (loading) return <Loader />;
    if (!user) return <div className="p-10 text-center text-gray-500">Please log in.</div>;

    const initial = (profile.name || profile.email || 'U').charAt(0).toUpperCase();

    return (
        <div className="max-w-7xl mx-auto px-4 py-8 pb-20">

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-8 items-start">
                {/* LEFT COLUMN: Profile Info (1/3 ratio) - No Card Style */}
                <div className="lg:col-span-1 space-y-8">

                    {/* Header / Avatar */}
                    <div className="flex flex-col items-center text-center">
                        <div className="w-28 h-28 bg-blue-600 rounded-full flex items-center justify-center text-5xl font-bold text-white shadow-lg mb-4">
                            {initial}
                        </div>
                        <h2 className="text-2xl font-bold text-gray-900 dark:text-white">{profile.name || 'User'}</h2>
                        <p className="text-gray-500 dark:text-slate-400 text-sm">{profile.email}</p>
                    </div>

                    {/* Personal Information */}
                    <div>
                        <div className="flex items-center justify-between mb-4 border-b border-gray-200 dark:border-slate-800 pb-2">
                            <h3 className="text-lg font-semibold text-gray-900 dark:text-white">Profile</h3>
                            {!isEditing ? (
                                <button
                                    onClick={() => setIsEditing(true)}
                                    className="flex items-center text-xs text-blue-600 dark:text-blue-400 hover:text-blue-500 dark:hover:text-blue-300 transition uppercase font-bold tracking-wider"
                                >
                                    <Edit2 size={14} className="mr-1" /> Edit
                                </button>
                            ) : (
                                <div className="flex items-center gap-2">
                                    <button
                                        onClick={() => setIsEditing(false)}
                                        className="p-1.5 text-gray-500 dark:text-slate-400 hover:text-gray-700 dark:hover:text-white transition"
                                    >
                                        <X size={18} />
                                    </button>
                                    <button
                                        onClick={handleSave}
                                        disabled={saving}
                                        className="flex items-center px-3 py-1 bg-blue-600 text-white rounded text-xs font-bold uppercase transition hover:bg-blue-500"
                                    >
                                        <Save size={14} className="mr-1" /> Save
                                    </button>
                                </div>
                            )}
                        </div>

                        <div className="space-y-5">
                            {/* Name */}
                            <div>
                                <label className="block text-xs font-bold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-1">Full Name</label>
                                {isEditing ? (
                                    <input
                                        type="text"
                                        value={profile.name}
                                        onChange={e => setProfile({ ...profile, name: e.target.value })}
                                        className="w-full bg-transparent border-b border-gray-300 dark:border-slate-700 text-gray-900 dark:text-white py-1 focus:outline-none focus:border-blue-500 transition-colors"
                                    />
                                ) : (
                                    <div className="text-gray-900 dark:text-white font-medium flex items-center">
                                        <User size={16} className="mr-3 text-gray-400 dark:text-slate-600" />
                                        {profile.name || 'Not set'}
                                    </div>
                                )}
                            </div>

                            {/* Email */}
                            <div>
                                <label className="block text-xs font-bold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-1">Email</label>
                                <div className="text-gray-900 dark:text-white font-medium flex items-center opacity-80">
                                    <Mail size={16} className="mr-3 text-gray-400 dark:text-slate-600" />
                                    {profile.email}
                                </div>
                            </div>

                            {/* Phone */}
                            <div>
                                <label className="block text-xs font-bold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-1">Phone</label>
                                {isEditing ? (
                                    <input
                                        type="tel"
                                        value={profile.phoneNumber}
                                        onChange={e => setProfile({ ...profile, phoneNumber: e.target.value })}
                                        placeholder="+1 (555) 000-0000"
                                        className="w-full bg-transparent border-b border-gray-300 dark:border-slate-700 text-gray-900 dark:text-white py-1 focus:outline-none focus:border-blue-500 transition-colors"
                                    />
                                ) : (
                                    <div className="text-gray-900 dark:text-white font-medium flex items-center">
                                        <Phone size={16} className="mr-3 text-gray-400 dark:text-slate-600" />
                                        {profile.phoneNumber || 'Not set'}
                                    </div>
                                )}
                            </div>

                            {/* DOB */}
                            <div>
                                <label className="block text-xs font-bold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-1">Birthday</label>
                                {isEditing ? (
                                    <input
                                        type="date"
                                        value={profile.dateOfBirth}
                                        onChange={e => setProfile({ ...profile, dateOfBirth: e.target.value })}
                                        className="w-full bg-transparent border-b border-gray-300 dark:border-slate-700 text-gray-900 dark:text-white py-1 focus:outline-none focus:border-blue-500 transition-colors"
                                    />
                                ) : (
                                    <div className="text-gray-900 dark:text-white font-medium flex items-center">
                                        <Calendar size={16} className="mr-3 text-gray-400 dark:text-slate-600" />
                                        {profile.dateOfBirth ? new Date(profile.dateOfBirth).toLocaleDateString() : 'Not set'}
                                    </div>
                                )}
                            </div>
                        </div>
                    </div>

                    {/* Interests */}
                    <div>
                        <h3 className="text-sm font-bold text-gray-900 dark:text-white mb-3 flex items-center border-b border-gray-200 dark:border-slate-800 pb-2">
                            Interests & Feed
                        </h3>
                        {isEditing ? (
                            <div className="flex flex-wrap gap-2">
                                {['Technology', 'Business', 'Politics', 'Science', 'Health', 'Sports', 'Entertainment', 'Lifestyle'].map(cat => (
                                    <button
                                        key={cat}
                                        onClick={() => {
                                            const current = profile.preferredCategories || [];
                                            const newCats = current.includes(cat)
                                                ? current.filter(c => c !== cat)
                                                : [...current, cat];
                                            setProfile({ ...profile, preferredCategories: newCats });
                                        }}
                                        className={`px-2 py-1 rounded text-[10px] font-bold uppercase tracking-wider border transition ${(profile.preferredCategories || []).includes(cat)
                                                ? 'bg-blue-600 border-blue-600 text-white'
                                                : 'border-gray-300 dark:border-slate-700 text-gray-500 dark:text-slate-400 hover:border-gray-400'
                                            }`}
                                    >
                                        {cat}
                                    </button>
                                ))}
                            </div>
                        ) : (
                            <div className="flex flex-wrap gap-2">
                                {(profile.preferredCategories && profile.preferredCategories.length > 0) ? (
                                    profile.preferredCategories.map(cat => (
                                        <span key={cat} className="px-2 py-1 bg-gray-100 dark:bg-slate-800 text-gray-700 dark:text-slate-300 rounded text-[10px] font-bold uppercase tracking-wider">
                                            {cat}
                                        </span>
                                    ))
                                ) : (
                                    <span className="text-gray-400 dark:text-slate-600 text-sm italic">No specific interests.</span>
                                )}
                            </div>
                        )}
                    </div>

                    {/* Settings */}
                    <div>
                        <h3 className="text-sm font-bold text-gray-900 dark:text-white mb-3 border-b border-gray-200 dark:border-slate-800 pb-2">Settings</h3>
                        <div className="space-y-3">
                            <div className="flex items-center justify-between">
                                <div className="flex items-center text-sm text-gray-700 dark:text-slate-300">
                                    {theme === 'dark' ? <Moon size={16} className="mr-2" /> : <Sun size={16} className="mr-2" />}
                                    Dark Mode
                                </div>
                                <button
                                    onClick={toggleTheme}
                                    className={`w-8 h-4 rounded-full relative transition-colors ${theme === 'dark' ? 'bg-blue-600' : 'bg-gray-300'}`}
                                >
                                    <div className={`absolute top-0.5 w-3 h-3 bg-white rounded-full transition-all ${theme === 'dark' ? 'left-4.5' : 'left-0.5'}`} />
                                </button>
                            </div>
                            <div className="flex items-center justify-between">
                                <div className="flex items-center text-sm text-gray-700 dark:text-slate-300">
                                    <Bell size={16} className="mr-2" />
                                    Notifications
                                </div>
                                <button
                                    onClick={() => setNotifications(!notifications)}
                                    className={`w-8 h-4 rounded-full relative transition-colors ${notifications ? 'bg-blue-600' : 'bg-gray-300'}`}
                                >
                                    <div className={`absolute top-0.5 w-3 h-3 bg-white rounded-full transition-all ${notifications ? 'left-4.5' : 'left-0.5'}`} />
                                </button>
                            </div>
                        </div>
                    </div>

                    {/* Logout */}
                    <button
                        onClick={logout}
                        className="w-full py-2 flex items-center justify-center text-red-600 dark:text-red-500 text-xs font-bold uppercase tracking-wider hover:bg-red-50 dark:hover:bg-red-900/10 rounded transition-colors"
                    >
                        <LogOut size={16} className="mr-2" /> Sign Out
                    </button>

                </div>

                {/* RIGHT COLUMN: Feed / History (2/3 ratio) */}
                <div className="lg:col-span-2">
                    <h2 className="text-xl font-bold text-gray-900 dark:text-white mb-6 border-l-4 border-blue-600 pl-3">Liked Articles</h2>

                    {history.length > 0 ? (
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            {history.map((article) => (
                                <div key={article.id} className="h-full">
                                    <ArticleCard article={article} />
                                </div>
                            ))}
                        </div>
                    ) : (
                        <div className="text-center py-20 bg-gray-50 dark:bg-slate-900/50 rounded-xl border border-dashed border-gray-300 dark:border-slate-800">
                            <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-2">No liked articles yet</h3>
                            <p className="text-gray-500 dark:text-slate-500 text-sm mb-6">Explore the feed and like articles to save them here.</p>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};
export default Profile;
