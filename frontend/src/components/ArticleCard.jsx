import { Link } from 'react-router-dom';
import { Calendar, Tag, Newspaper, Heart, Bookmark } from 'lucide-react';
import SentimentBadge from './SentimentBadge';
import BiasMeter from './BiasMeter';
import { useState } from 'react';
import apiClient from '../api/apiClient';
import { useAuth } from '../context/AuthContext';

const ArticleCard = ({ article }) => {
    const { user } = useAuth();
    const date = new Date(article.publishedAt).toLocaleDateString('en-US', { month: 'short', day: 'numeric' });

    // In a real app, these initial states would come from the API (isLiked, isSaved)
    const [liked, setLiked] = useState(false);
    const [saved, setSaved] = useState(false);

    const toggleInteraction = async (e, type) => {
        e.preventDefault(); // Prevent card click
        if (!user) return;

        // Optimistic Update
        if (type === 'LIKE') setLiked(!liked);
        if (type === 'SAVE') setSaved(!saved);

        try {
            await apiClient.post(`/interactions/${type}/${article.id}`, null, {
                params: { userId: user.id }
            });
        } catch (err) {
            console.error(err);
            // Revert on error
            if (type === 'LIKE') setLiked(!liked);
            if (type === 'SAVE') setSaved(!saved);
        }
    };

    return (
        <div className="group bg-white dark:bg-slate-900 rounded-xl border border-gray-200 dark:border-slate-800 overflow-hidden hover:border-blue-500 dark:hover:border-blue-500 hover:shadow-2xl hover:shadow-blue-900/10 dark:hover:shadow-blue-900/40 hover:-translate-y-2 transition-all duration-300 ease-out h-full flex flex-col relative">

            {/* Top Row: Category • Source */}
            <div className="px-5 pt-5 pb-2 flex items-center justify-between">
                <div className="flex items-center space-x-2 text-xs font-bold tracking-wide">
                    <span className="text-blue-600 dark:text-blue-400 uppercase">{article.category || 'General'}</span>
                    <span className="text-gray-400 dark:text-slate-600">•</span>
                    <span className="text-gray-500 dark:text-slate-300 flex items-center">
                        {article.sourceName || 'News'}
                        {article.credibilityScore >= 7 && <span className="ml-1 text-green-500 text-[10px]">✔</span>}
                    </span>
                </div>

                {/* Actions */}
                <div className="flex space-x-3 text-gray-400 dark:text-slate-400">
                    <button onClick={(e) => toggleInteraction(e, 'SAVE')} className={`hover:text-blue-500 dark:hover:text-blue-400 transition ${saved ? 'text-blue-500 dark:text-blue-400' : ''}`}>
                        <Bookmark size={16} fill={saved ? "currentColor" : "none"} />
                    </button>
                    <button onClick={(e) => toggleInteraction(e, 'LIKE')} className={`hover:text-red-500 dark:hover:text-red-400 transition ${liked ? 'text-red-500 dark:text-red-400' : ''}`}>
                        <Heart size={16} fill={liked ? "currentColor" : "none"} />
                    </button>
                </div>
            </div>

            {/* Main Content */}
            <div className="px-5 pb-2 flex-1 relative">
                <Link to={`/articles/${article.id}`} className="block group-hover:opacity-90 transition-opacity">
                    <h3 className="text-lg font-bold text-gray-900 dark:text-white leading-snug mb-3">
                        {article.title}
                    </h3>
                    <p className="text-sm text-gray-600 dark:text-slate-400 line-clamp-2 leading-relaxed mb-4">
                        {article.description}
                    </p>
                </Link>
            </div>

            {/* Footer / Meta */}
            <div className="px-5 pb-5 flex items-center gap-3">
                <div className="text-xs text-gray-500 dark:text-slate-500 font-medium">{date}</div>

                {/* Sentiment Badge - Pill Style */}
                <div className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${article.sentiment === 'POSITIVE' ? 'bg-green-100 dark:bg-green-900/40 text-green-700 dark:text-green-400 border border-green-200 dark:border-green-900' :
                    article.sentiment === 'NEGATIVE' ? 'bg-red-100 dark:bg-red-900/40 text-red-700 dark:text-red-400 border border-red-200 dark:border-red-900' :
                        'bg-gray-100 dark:bg-slate-800 text-gray-600 dark:text-slate-400 border border-gray-200 dark:border-slate-700'
                    }`}>
                    {article.sentiment || 'NEUTRAL'}
                </div>

                {/* Bias Badge - Pill Style */}
                {article.biasScore !== undefined && (
                    <div className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${article.biasScore < 30 ? 'bg-green-100 dark:bg-green-900/40 text-green-700 dark:text-green-400 border border-green-200 dark:border-green-900' :
                        article.biasScore < 60 ? 'bg-yellow-100 dark:bg-yellow-900/40 text-yellow-700 dark:text-yellow-500 border border-yellow-200 dark:border-yellow-900' :
                            'bg-red-100 dark:bg-red-900/40 text-red-700 dark:text-red-400 border border-red-200 dark:border-red-900'
                        }`}>
                        {article.biasScore < 30 ? 'Low Bias' : 'Bias Detected'}
                    </div>
                )}
            </div>

            {/* Footer Link */}
            <div className="px-5 pb-4 pt-2 border-t border-gray-100 dark:border-slate-800/50">
                <Link to={`/articles/${article.id}`} className="flex items-center text-xs font-medium text-gray-500 dark:text-slate-500 hover:text-blue-600 dark:hover:text-blue-400 transition-colors">
                    <span className="mr-1">Why this article?</span>
                    <span className="text-blue-600 dark:text-blue-500">Trending topic</span>
                </Link>
            </div>
        </div>
    );
};

export default ArticleCard;
