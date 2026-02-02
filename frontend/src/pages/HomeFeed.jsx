import { useState, useEffect } from 'react';
import apiClient from '../api/apiClient';
import ArticleCard from '../components/ArticleCard';
import Loader from '../components/Loader';
import { useAuth } from '../context/AuthContext';

const HomeFeed = () => {
    const { user } = useAuth();
    const [articles, setArticles] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [selectedCategory, setSelectedCategory] = useState(null);
    const [selectedSentiment, setSelectedSentiment] = useState('All');
    const [groupedArticles, setGroupedArticles] = useState({});

    const categories = ["For You", "Technology", "Politics", "Sports", "Entertainment", "Business", "Lifestyle", "Health", "Science"];

    useEffect(() => {
        const fetchFeed = async () => {
            if (!user) return;
            try {
                setLoading(true);
                let response;

                if (selectedCategory && selectedCategory !== "For You") {
                    // Fetch by category
                    response = await apiClient.get('/articles/search', {
                        params: { category: selectedCategory }
                    });
                } else {
                    // Personalized Feed
                    response = await apiClient.get(`/articles/feed?userId=${user.id}`);
                }

                setArticles(response.data);

                // Group by category for "For You" view (re-run this when sentiment changes too)
                // We'll move grouping to a separate effect or use memo, but for now lets just store raw articles
                // and compute groups in render or effect.
                // Actually, best to update the grouping util to respect filters.

                setError(null);
            } catch (err) {
                console.error("Failed to fetch feed:", err);
                setError("Failed to load articles. Please try again.");
            } finally {
                setLoading(false);
            }
        };

        fetchFeed();
    }, [user, selectedCategory]);

    // Filtering & Grouping Effect
    useEffect(() => {
        let filtered = articles;

        // Filter by Sentiment
        if (selectedSentiment !== 'All') {
            filtered = filtered.filter(a => a.sentiment && a.sentiment.toUpperCase() === selectedSentiment.toUpperCase());
        }

        // Grouping
        if (!selectedCategory || selectedCategory === "For You") {
            const grouped = filtered.reduce((acc, article) => {
                let cat = article.category || "Top Stories";
                if (cat === "General") cat = "Top Stories"; // Rename General to Top Stories instead of hiding

                if (!acc[cat]) acc[cat] = [];
                acc[cat].push(article);
                return acc;
            }, {});
            setGroupedArticles(grouped);
        }
    }, [articles, selectedSentiment, selectedCategory]);

    if (loading && !articles.length) return <Loader />;

    return (
        <div className="max-w-5xl mx-auto px-4 py-8 pb-20">
            <header className="mb-10">
                <div className="flex items-center justify-between mb-2">
                    <h1 className="text-3xl font-bold text-gray-900 dark:text-white">Feed You Like</h1>
                </div>
                <p className="text-slate-600 dark:text-slate-400 mb-8">
                    Personalized news with User Trust analysis
                </p>

                {/* Filters Section */}
                <div className="space-y-4">
                    {/* Interests / Categories */}
                    <div className="flex items-center flex-wrap gap-3">
                        <span className="text-sm font-medium text-slate-700 dark:text-slate-500 mr-2">Interests:</span>
                        {categories.map((cat) => (
                            <button
                                key={cat}
                                onClick={() => setSelectedCategory(cat === "For You" ? null : cat)}
                                className={`px-4 py-1.5 rounded-full text-sm font-medium transition-all duration-200 border ${(selectedCategory === cat || (!selectedCategory && cat === "For You"))
                                    ? 'bg-slate-800 text-white border-slate-700 shadow-sm'
                                    : 'bg-transparent text-slate-400 border-slate-800 hover:border-slate-600 hover:text-slate-200'
                                    }`}
                            >
                                {cat}
                            </button>
                        ))}
                    </div>

                    {/* Sentiment Filter */}
                    <div className="flex items-center gap-3">
                        <span className="text-sm font-medium text-slate-500 mr-2">Sentiment:</span>
                        {['All', 'POSITIVE', 'NEUTRAL', 'NEGATIVE'].map((sent) => (
                            <button
                                key={sent}
                                onClick={() => setSelectedSentiment(sent)}
                                className={`px-4 py-1.5 rounded-full text-sm font-medium border transition-all ${selectedSentiment === sent
                                    ? 'bg-blue-600 text-white border-blue-500 shadow-md'
                                    : 'bg-transparent text-slate-400 border-slate-800 hover:border-slate-600'
                                    }`}
                            >
                                {sent.charAt(0).toUpperCase() + sent.slice(1).toLowerCase()}
                            </button>
                        ))}
                    </div>
                </div>
            </header>

            {error && (
                <div className="mb-4 p-4 bg-red-50 dark:bg-red-900/20 text-red-700 dark:text-red-300 rounded-md">
                    {error}
                </div>
            )}

            {loading && (
                <div className="flex justify-center py-12">
                    <Loader />
                </div>
            )}

            {!loading && articles.length === 0 && !error && (
                <div className="text-center p-12 bg-gray-50 dark:bg-slate-800 rounded-2xl border border-dashed border-gray-200 dark:border-gray-700">
                    <p className="text-gray-500 dark:text-gray-400 text-lg">No articles found for "{selectedCategory}".</p>
                </div>
            )}

            {(!selectedCategory || selectedCategory === "For You") ? (
                <div className="space-y-12">
                    {Object.keys(groupedArticles).length > 0 ? (
                        Object.entries(groupedArticles).map(([category, items]) => (
                            <section key={category}>
                                <div className="flex items-center gap-3 mb-6">
                                    <h2 className="text-2xl font-bold text-gray-900 dark:text-white">{category}</h2>
                                    <span className="px-2.5 py-0.5 rounded-full bg-slate-200 dark:bg-slate-800 text-slate-600 dark:text-slate-400 text-xs font-semibold border border-slate-300 dark:border-slate-700">
                                        {items.length} articles
                                    </span>
                                </div>
                                <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                                    {items.map((article) => (
                                        <ArticleCard key={article.id} article={article} />
                                    ))}
                                </div>
                            </section>
                        ))
                    ) : (
                        !loading && !error && <div className="text-center text-slate-500 py-12">No articles found in your feed.</div>
                    )}
                </div>
            ) : (
                <div>
                    <div className="flex items-center gap-3 mb-6">
                        <h2 className="text-2xl font-bold text-white">{selectedCategory}</h2>
                        <span className="px-2.5 py-0.5 rounded-full bg-slate-800 text-slate-400 text-xs font-semibold border border-slate-700">
                            {articles.length} articles
                        </span>
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                        {articles
                            .filter(a => selectedSentiment === 'All' || (a.sentiment && a.sentiment.toUpperCase() === selectedSentiment.toUpperCase()))
                            .map((article) => (
                                <ArticleCard key={article.id} article={article} />
                            ))}
                    </div>
                </div>
            )}
        </div>
    );
};

export default HomeFeed;
