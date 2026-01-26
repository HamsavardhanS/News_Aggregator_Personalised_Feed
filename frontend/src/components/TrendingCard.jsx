import { TrendingUp, FileText } from 'lucide-react';
import { Link } from 'react-router-dom';

const TrendingCard = ({ topic }) => {
    // topic: { topic, articleCount24h, trendMomentum, trendCategory, sentimentBreakdown }

    let momentumColor = 'text-green-600';
    if (topic.trendMomentum < 1) momentumColor = 'text-gray-500';

    return (
        <Link to={`/search?keyword=${topic.topic}`} className="block">
            <div className="bg-white border border-gray-200 rounded-lg p-5 hover:shadow-lg transition-all cursor-pointer">
                <div className="flex justify-between items-start mb-2">
                    <h3 className="text-xl font-bold text-gray-900 capitalize">{topic.topic}</h3>
                    <span className={`text-xs font-bold px-2 py-1 rounded bg-blue-50 text-blue-700`}>
                        {topic.trendCategory}
                    </span>
                </div>

                <div className="flex items-center space-x-6 text-sm text-gray-600 mt-4">
                    <div className="flex items-center">
                        <FileText size={16} className="mr-1.5" />
                        <span className="font-semibold text-gray-900 mr-1">{topic.articleCount24h}</span> articles
                    </div>

                    <div className="flex items-center">
                        <TrendingUp size={16} className={`mr-1.5 ${momentumColor}`} />
                        <span className={`font-semibold ${momentumColor}`}>
                            {topic.trendMomentum?.toFixed(1)}x
                        </span>
                        <span className="ml-1 text-gray-400 text-xs">momentum</span>
                    </div>
                </div>
            </div>
        </Link>
    );
};

export default TrendingCard;
