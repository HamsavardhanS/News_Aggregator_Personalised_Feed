import { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import apiClient from '../api/apiClient';
import ArticleCard from '../components/ArticleCard';
import Loader from '../components/Loader';
import { Search as SearchIcon, Filter } from 'lucide-react';

const Search = () => {
    const [searchParams, setSearchParams] = useSearchParams();
    const initialQuery = searchParams.get('keyword') || '';

    const [keyword, setKeyword] = useState(initialQuery);
    const [articles, setArticles] = useState([]);
    const [loading, setLoading] = useState(false);
    const [filters, setFilters] = useState({
        category: '',
        sentiment: ''
    });

    const categories = ['General', 'Technology', 'Business', 'Politics', 'Health', 'Science'];
    const sentiments = ['POSITIVE', 'NEGATIVE', 'NEUTRAL'];

    const doSearch = async () => {
        setLoading(true);
        try {
            const params = {
                keyword: keyword,
                category: filters.category || null,
                sentiment: filters.sentiment || null,
                source: filters.source || null,
                fromDate: filters.fromDate ? new Date(filters.fromDate).toISOString() : null,
                toDate: filters.toDate ? new Date(filters.toDate).toISOString() : null
            };

            // Clean params
            Object.keys(params).forEach(key => !params[key] && delete params[key]);

            const res = await apiClient.get('/articles/search', { params });
            setArticles(res.data);
        } catch (e) {
            console.error(e);
            setArticles([]);
        } finally {
            setLoading(false);
        }
    };

    // Initial load if keyword exists
    useEffect(() => {
        if (initialQuery) doSearch();
    }, []);

    // Instant Search with Debounce
    useEffect(() => {
        if (keyword.trim().length < 2) return;

        const delayDebounceFn = setTimeout(() => {
            setSearchParams({ keyword });
            doSearch();
        }, 500); // 500ms debounce

        return () => clearTimeout(delayDebounceFn);
    }, [keyword]);

    const handleSearch = (e) => {
        e.preventDefault();
        setSearchParams({ keyword });
        doSearch();
    };

    return (
        <div className="max-w-4xl mx-auto px-4 py-8 pb-20">
            <h1 className="text-2xl font-bold mb-6 flex items-center text-gray-900 dark:text-white">
                <SearchIcon className="mr-2" /> Search News
            </h1>

            <div className="bg-white dark:bg-slate-800 p-6 rounded-lg shadow-sm border border-gray-200 dark:border-slate-700 mb-8">
                <form onSubmit={handleSearch} className="flex gap-2 mb-4">
                    <input
                        type="text"
                        className="flex-1 p-3 border border-gray-300 dark:border-slate-600 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none bg-white dark:bg-slate-900 text-gray-900 dark:text-white placeholder-gray-400"
                        placeholder="Search keywords..."
                        value={keyword}
                        onChange={(e) => setKeyword(e.target.value)}
                    />
                    <button type="submit" className="bg-blue-600 text-white px-6 py-3 rounded-lg font-medium hover:bg-blue-700 transition-colors">
                        Search
                    </button>
                </form>

                <div className="flex flex-wrap gap-4 items-center">
                    <div className="flex items-center text-sm text-gray-500 dark:text-gray-400">
                        <Filter size={16} className="mr-1" /> Filters:
                    </div>

                    <select
                        className="p-2 border border-gray-300 dark:border-slate-600 rounded text-sm bg-white dark:bg-slate-900 text-gray-700 dark:text-gray-200"
                        value={filters.category}
                        onChange={(e) => setFilters({ ...filters, category: e.target.value })}
                    >
                        <option value="">All Categories</option>
                        {categories.map(c => <option key={c} value={c}>{c}</option>)}
                    </select>

                    <select
                        className="p-2 border border-gray-300 dark:border-slate-600 rounded text-sm bg-white dark:bg-slate-900 text-gray-700 dark:text-gray-200"
                        value={filters.sentiment}
                        onChange={(e) => setFilters({ ...filters, sentiment: e.target.value })}
                    >
                        <option value="">All Sentiments</option>
                        {sentiments.map(s => <option key={s} value={s}>{s}</option>)}
                    </select>

                    <input
                        type="text"
                        placeholder="Source (e.g. BBC)"
                        className="p-2 border border-gray-300 dark:border-slate-600 rounded text-sm bg-white dark:bg-slate-900 text-gray-700 dark:text-gray-200 placeholder-gray-400"
                        value={filters.source || ''}
                        onChange={(e) => setFilters({ ...filters, source: e.target.value })}
                    />

                    <div className="flex items-center space-x-2">
                        <span className="text-xs text-gray-500 dark:text-gray-400">From:</span>
                        <input
                            type="date"
                            className="p-2 border border-gray-300 dark:border-slate-600 rounded text-sm bg-white dark:bg-slate-900 text-gray-700 dark:text-gray-200"
                            value={filters.fromDate || ''}
                            onChange={(e) => setFilters({ ...filters, fromDate: e.target.value })}
                        />
                    </div>
                </div>
            </div>

            {loading ? (
                <Loader />
            ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    {articles.map(article => (
                        <ArticleCard key={article.id} article={article} />
                    ))}
                    {articles.length === 0 && !loading && (
                        <p className="col-span-full text-center text-gray-500 dark:text-gray-400 py-10">
                            No results found. Try adjusting query or filters.
                        </p>
                    )}
                </div>
            )}
        </div>
    );
};

export default Search;
