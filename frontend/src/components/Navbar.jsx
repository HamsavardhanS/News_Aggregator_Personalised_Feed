import { Link, useLocation } from 'react-router-dom';
import { Newspaper, Search, TrendingUp, Users, BookOpen } from 'lucide-react';

const Navbar = () => {
    const location = useLocation();

    const isActive = (path) => {
        return location.pathname === path ? 'text-blue-600' : 'text-gray-500 hover:text-gray-900';
    };

    return (
        <nav className="fixed bottom-0 w-full bg-white border-t border-gray-200 md:relative md:border-t-0 md:border-b z-50">
            <div className="max-w-4xl mx-auto px-4">
                <div className="flex justify-between md:justify-start md:space-x-8 h-16 items-center">

                    <Link to="/" className={`flex flex-col md:flex-row items-center space-x-1 ${isActive('/')}`}>
                        <Newspaper size={24} />
                        <span className="text-xs md:text-sm font-medium">Feed</span>
                    </Link>

                    <Link to="/search" className={`flex flex-col md:flex-row items-center space-x-1 ${isActive('/search')}`}>
                        <Search size={24} />
                        <span className="text-xs md:text-sm font-medium">Search</span>
                    </Link>

                    <Link to="/trending" className={`flex flex-col md:flex-row items-center space-x-1 ${isActive('/trending')}`}>
                        <TrendingUp size={24} />
                        <span className="text-xs md:text-sm font-medium">Trending</span>
                    </Link>

                    <Link to="/sources" className={`flex flex-col md:flex-row items-center space-x-1 ${isActive('/sources')}`}>
                        <BookOpen size={24} />
                        <span className="text-xs md:text-sm font-medium">Sources</span>
                    </Link>

                    <Link to="/profile" className={`flex flex-col md:flex-row items-center space-x-1 ${isActive('/profile')}`}>
                        <Users size={24} />
                        <span className="text-xs md:text-sm font-medium">Profile</span>
                    </Link>
                </div>
            </div>
        </nav>
    );
};

export default Navbar;
