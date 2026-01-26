import { useNavigate, useLocation, Link, Outlet } from 'react-router-dom';
import { Newspaper, Search, TrendingUp, BookOpen, User, LogOut, Menu, Bookmark, Moon, Sun } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { useState } from 'react';

const Layout = () => {
    const { user, logout } = useAuth();
    const { theme, toggleTheme } = useTheme();
    const location = useLocation();
    const navigate = useNavigate();

    const navItems = [
        { icon: Newspaper, label: 'Feed', path: '/' },
        { icon: Search, label: 'Search', path: '/search' },
        { icon: TrendingUp, label: 'Trending', path: '/trending' },
        { icon: Bookmark, label: 'Saved', path: '/saved' },
        { icon: User, label: 'Profile', path: '/profile' },
    ];

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    const isActive = (path) => location.pathname === path;

    return (
        <div className="min-h-screen bg-slate-50 dark:bg-slate-900 flex flex-col md:flex-row transition-colors duration-300">

            {/* 1. Desktop/Tablet Sidebar (Fixed) */}
            <aside className="hidden md:flex flex-col w-20 lg:w-64 bg-white dark:bg-slate-800 border-r border-gray-100 dark:border-gray-700 h-screen fixed top-0 left-0 transition-all duration-300 z-40">
                <Link to="/" className="p-6 flex items-center justify-center lg:justify-start hover:opacity-80 transition-opacity">
                    <div className="w-8 h-8 bg-blue-600 rounded-xl flex-shrink-0"></div>
                    <span className="ml-3 font-bold text-xl tracking-tight hidden lg:block text-slate-900 dark:text-white">NeoHack</span>
                </Link>

                <nav className="flex-1 px-4 space-y-2 mt-4">
                    {navItems.map((item) => (
                        <Link
                            key={item.path}
                            to={item.path}
                            className={`flex items-center px-4 py-3 rounded-xl transition-all duration-200 group ${isActive(item.path)
                                ? 'bg-blue-50 dark:bg-blue-900/30 text-blue-600 dark:text-blue-400 shadow-sm'
                                : 'text-slate-500 dark:text-slate-400 hover:bg-slate-50 dark:hover:bg-slate-700/50 hover:text-slate-900 dark:hover:text-slate-100'
                                }`}
                        >
                            <item.icon size={22} className={isActive(item.path) ? 'stroke-[2.5px]' : 'stroke-[1.5px]'} />
                            <span className="ml-3 font-medium hidden lg:block">{item.label}</span>
                        </Link>
                    ))}
                </nav>

                <div className="p-4 border-t border-gray-100 dark:border-gray-700">
                    <button
                        onClick={toggleTheme}
                        className="flex items-center w-full px-4 py-3 text-slate-500 dark:text-slate-400 hover:bg-slate-50 dark:hover:bg-slate-700 rounded-xl transition-colors mb-2"
                    >
                        {theme === 'light' ? <Moon size={20} /> : <Sun size={20} />}
                        <span className="ml-3 font-medium hidden lg:block">{theme === 'light' ? 'Dark Mode' : 'Light Mode'}</span>
                    </button>

                    <button
                        onClick={handleLogout}
                        className="flex items-center w-full px-4 py-3 text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 rounded-xl transition-colors"
                    >
                        <LogOut size={20} />
                        <span className="ml-3 font-medium hidden lg:block">Logout</span>
                    </button>
                </div>
            </aside>

            {/* 2. Main Content Area */}
            <main className="flex-1 min-w-0 pb-20 md:pb-0 md:ml-20 lg:ml-64">
                {/* Mobile Header */}
                <div className="md:hidden bg-white/80 dark:bg-slate-900/80 backdrop-blur-md sticky top-0 z-30 px-4 py-3 border-b border-gray-100 dark:border-gray-800 flex items-center justify-between">
                    <Link to="/" className="flex items-center">
                        <div className="w-8 h-8 bg-blue-600 rounded-lg mr-3"></div>
                        <span className="font-bold text-lg text-slate-900 dark:text-white">NeoHack</span>
                    </Link>
                    <button onClick={handleLogout} className="p-2 text-slate-500"><LogOut size={20} /></button>
                </div>

                <div className="p-4 lg:p-8 max-w-7xl mx-auto">
                    <Outlet />
                </div>
            </main>

            {/* 3. Mobile Bottom Nav (Hidden on Desktop) */}
            <nav className="md:hidden fixed bottom-0 w-full bg-white border-t border-gray-200 z-50 pb-safe">
                <div className="flex justify-around items-center h-16">
                    {navItems.map((item) => (
                        <Link
                            key={item.path}
                            to={item.path}
                            className={`flex flex-col items-center justify-center w-full h-full space-y-1 ${isActive(item.path) ? 'text-blue-600' : 'text-slate-400'
                                }`}
                        >
                            <item.icon size={24} className={isActive(item.path) ? 'fill-blue-100/50 stroke-[2.5px]' : 'stroke-[1.5px]'} />
                            <span className="text-[10px] font-medium">{item.label}</span>
                        </Link>
                    ))}
                </div>
            </nav>

        </div>
    );
};

export default Layout;
