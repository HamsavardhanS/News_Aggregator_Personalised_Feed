import { useState, useEffect } from 'react';
import apiClient from '../api/apiClient';
import TrendingCard from '../components/TrendingCard';
import Loader from '../components/Loader';
import { TrendingUp } from 'lucide-react';

const Trending = () => {
    const [topics, setTopics] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchTrends = async () => {
            try {
                const res = await apiClient.get('/trending');
                setTopics(res.data);
            } catch (e) {
                console.error("Failed to fetch trends", e);
            } finally {
                setLoading(false);
            }
        };
        fetchTrends();
    }, []);

    if (loading) return <Loader />;

    return (
        <div className="max-w-4xl mx-auto px-4 py-8 pb-20">
            <div className="flex items-center mb-8">
                <TrendingUp className="w-8 h-8 text-blue-600 mr-3" />
                <h1 className="text-2xl font-bold text-gray-900">Trending Topics</h1>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {topics.map((t, i) => (
                    <TrendingCard key={i} topic={t} />
                ))}
            </div>

            {topics.length === 0 && (
                <div className="text-center p-12 bg-gray-50 rounded-lg text-gray-500">
                    No heavy trending topics detected right now.
                </div>
            )}
        </div>
    );
};

export default Trending;
