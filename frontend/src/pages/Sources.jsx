import { useState, useEffect } from 'react';
import apiClient from '../api/apiClient';
import Loader from '../components/Loader';
import SourceCard from '../components/SourceCard';
import { BookOpen } from 'lucide-react';

const Sources = () => {
    const [sources, setSources] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchSources = async () => {
            try {
                const res = await apiClient.get('/sources');
                setSources(res.data);
            } catch (e) {
                console.error("Failed", e);
            } finally {
                setLoading(false);
            }
        };
        fetchSources();
    }, []);

    if (loading) return <Loader />;

    return (
        <div className="max-w-4xl mx-auto px-4 py-8 pb-20">
            <h1 className="text-2xl font-bold mb-8 flex items-center">
                <BookOpen className="mr-3 text-blue-600" /> Trusted Sources
            </h1>

            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-6">
                {sources.map(s => <SourceCard key={s.id} source={s} />)}
            </div>
        </div>
    );
};

export default Sources;
