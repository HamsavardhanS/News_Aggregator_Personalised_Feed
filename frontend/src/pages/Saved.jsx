import { useState, useEffect } from 'react';
import apiClient from '../api/apiClient';
import ArticleCard from '../components/ArticleCard';
import Loader from '../components/Loader';
import { Bookmark } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const Saved = () => {
    const { user } = useAuth();
    const [articles, setArticles] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchSaved = async () => {
            if (!user) return;
            try {
                const res = await apiClient.get('/interactions/saved', { params: { userId: user.id } });
                setArticles(res.data);
            } catch (e) {
                console.error(e);
            } finally {
                setLoading(false);
            }
        };
        fetchSaved();
    }, [user]);

    if (loading) return <Loader />;

    return (
        <div className="max-w-4xl mx-auto px-4 py-8 pb-20">
            <h1 className="text-2xl font-bold mb-8 flex items-center">
                <Bookmark className="mr-3 text-blue-600" /> Saved Articles
            </h1>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {articles.map(art => <ArticleCard key={art.id} article={art} />)}
                {articles.length === 0 && (
                    <div className="col-span-full text-center py-20 text-gray-400">
                        <Bookmark size={48} className="mx-auto mb-4 opacity-50" />
                        <p>No saved articles yet.</p>
                    </div>
                )}
            </div>
        </div>
    );
};

export default Saved;
