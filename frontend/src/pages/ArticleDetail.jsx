import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import apiClient from '../api/apiClient';
import Loader from '../components/Loader';
import ArticleCard from '../components/ArticleCard';
import SentimentBadge from '../components/SentimentBadge';
import BiasMeter from '../components/BiasMeter';
import { Share2, ExternalLink } from 'lucide-react';
import { PieChart, Pie, Cell, Tooltip, Legend, ResponsiveContainer, BarChart, Bar, XAxis, YAxis } from 'recharts';

const ArticleDetail = () => {
    const { id } = useParams();
    const [article, setArticle] = useState(null);
    const [sentiment, setSentiment] = useState(null);
    const [bias, setBias] = useState(null);
    const [related, setRelated] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchAll = async () => {
            setLoading(true);
            try {
                const [artRes, sentRes, biasRes, relRes] = await Promise.all([
                    apiClient.get(`/articles/${id}`),
                    apiClient.get(`/analysis/sentiment/${id}`),
                    apiClient.get(`/analysis/bias/${id}`),
                    apiClient.get(`/articles/${id}/related`)
                ]);

                setArticle(artRes.data);
                setSentiment(sentRes.data);
                setBias(biasRes.data);
                setRelated(relRes.data);
            } catch (err) {
                console.error("Error fetching article details", err);
            } finally {
                setLoading(false);
            }
        };
        fetchAll();
    }, [id]);

    if (loading) return <Loader />;
    if (!article) return <div className="p-8 text-center">Article not found.</div>;

    // Chart Data Preparation
    const sentimentData = [
        { name: 'Confidence', value: sentiment?.confidence * 100 },
        { name: 'Uncertainty', value: 100 - (sentiment?.confidence * 100) }
    ];
    const COLORS = ['#0088FE', '#E5E7EB'];

    return (
        <div className="max-w-4xl mx-auto px-4 py-8 pb-20">

            {/* Header */}
            {/* Header */}
            <div className="mb-8">
                <div className="flex items-center space-x-2 text-sm text-gray-500 dark:text-gray-400 mb-2">
                    <span className="font-bold text-blue-600 dark:text-blue-400 uppercase">{article.sourceName}</span>
                    <span>•</span>
                    <span>{new Date(article.publishedAt).toLocaleDateString()}</span>
                    <span>•</span>
                    <span>{article.category}</span>
                </div>
                <h1 className="text-3xl font-bold text-gray-900 dark:text-white mb-4 leading-tight">{article.title}</h1>

                {/* Summary Section */}
                <div className="bg-blue-50 dark:bg-blue-900/20 p-4 rounded-xl mb-6 border border-blue-100 dark:border-blue-900/30">
                    <h3 className="text-sm font-bold text-blue-800 dark:text-blue-300 uppercase tracking-wider mb-2">Summary</h3>
                    <p className="text-lg text-gray-800 dark:text-gray-200 leading-relaxed font-medium">
                        {article.description || "No summary available."}
                    </p>
                </div>

                <div className="prose dark:prose-invert max-w-none text-gray-700 dark:text-gray-300 leading-relaxed mb-6">
                    {article.content && article.content !== article.description ? article.content : null}
                </div>

                <div className="flex space-x-4">
                    <a href={article.url} target="_blank" rel="noopener noreferrer"
                        className="inline-flex items-center px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
                        <ExternalLink size={16} className="mr-2" /> Read Full Article
                    </a>
                    <button className="inline-flex items-center px-4 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50">
                        <Share2 size={16} className="mr-2" /> Share
                    </button>
                </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-8 mb-12">
                {/* Sentiment Analysis Section */}
                <div className="bg-white dark:bg-slate-800 p-6 rounded-xl shadow-sm border border-gray-100 dark:border-gray-700">
                    <h3 className="text-lg font-bold mb-4 border-b dark:border-gray-700 pb-2 text-gray-900 dark:text-white">Sentiment Analysis</h3>
                    <div className="flex items-center justify-between mb-4">
                        <span className="text-gray-600 dark:text-gray-400">Verdict:</span>
                        <SentimentBadge sentiment={sentiment?.sentimentLabel} score={sentiment?.score} />
                    </div>

                    <div className="h-40 w-full mb-4">
                        <ResponsiveContainer>
                            <PieChart>
                                <Pie data={sentimentData} innerRadius={40} outerRadius={60} paddingAngle={5} dataKey="value">
                                    <Cell fill={sentiment?.sentimentLabel === 'POSITIVE' ? '#10B981' : (sentiment?.sentimentLabel === 'NEGATIVE' ? '#EF4444' : '#6B7280')} />
                                    <Cell fill="#E5E7EB" />
                                </Pie>
                                <Tooltip />
                                <Legend verticalAlign="bottom" height={36} />
                            </PieChart>
                        </ResponsiveContainer>
                        <p className="text-center text-xs text-gray-500 mt-[-10px]">Confidence Score</p>
                    </div>

                    <div>
                        <p className="text-sm font-semibold text-gray-700 dark:text-gray-300 mb-2">Driving Keywords:</p>
                        <div className="flex flex-wrap gap-2">
                            {sentiment?.drivingKeywords?.map(k => (
                                <span key={k} className="px-2 py-1 bg-gray-100 dark:bg-slate-700 text-gray-600 dark:text-gray-300 text-xs rounded-md">{k}</span>
                            ))}
                            {(!sentiment?.drivingKeywords || sentiment.drivingKeywords.length === 0) && <span className="text-xs text-gray-400">None detected</span>}
                        </div>
                    </div>
                </div>

                {/* Bias Analysis Section */}
                <div className="bg-white dark:bg-slate-800 p-6 rounded-xl shadow-sm border border-gray-100 dark:border-gray-700">
                    <h3 className="text-lg font-bold mb-4 border-b dark:border-gray-700 pb-2 text-gray-900 dark:text-white">Bias & Reliability</h3>
                    <div className="mb-6">
                        <BiasMeter biasScore={bias?.biasScore} biasCategory={bias?.biasCategory} />
                    </div>

                    <div className="mb-4">
                        <p className="text-sm font-semibold text-gray-700 dark:text-gray-300 mb-2">Loaded/Biased Words:</p>
                        <div className="flex flex-wrap gap-2">
                            {bias?.loadedWords?.map(w => (
                                <span key={w} className="px-2 py-1 bg-yellow-50 text-yellow-700 border border-yellow-100 text-xs rounded-md">{w}</span>
                            ))}
                            {(!bias?.loadedWords || bias.loadedWords.length === 0) && <span className="text-xs text-green-600">No loaded language detected.</span>}
                        </div>
                    </div>

                    <div>
                        <p className="text-sm font-semibold text-gray-700 mb-2">Indicators:</p>
                        <ul className="list-disc list-inside text-xs text-gray-600 space-y-1">
                            {bias?.detectedIndicators?.map((ind, i) => <li key={i}>{ind}</li>)}
                            {(!bias?.detectedIndicators || bias.detectedIndicators.length === 0) && <li>No specific bias indicators found.</li>}
                        </ul>
                    </div>
                </div>
            </div>

            {/* Related Articles */}
            <div className="mb-8">
                <h2 className="text-2xl font-bold text-gray-900 dark:text-white mb-6">Related Coverage</h2>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    {related.map(art => (
                        <ArticleCard key={art.id} article={art} />
                    ))}
                    {related.length === 0 && <p className="text-gray-500">No related articles found.</p>}
                </div>
            </div>

        </div>
    );
};

export default ArticleDetail;
