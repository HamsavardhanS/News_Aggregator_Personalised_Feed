import { Shield, Globe } from 'lucide-react';

const SourceCard = ({ source }) => {
    let credibilityColor = 'text-green-600';
    if (source.credibilityScore < 7) credibilityColor = 'text-yellow-600';
    if (source.credibilityScore < 5) credibilityColor = 'text-red-600';

    return (
        <div className="bg-white border boundary-gray-200 rounded-lg p-5 hover:shadow-md transition-shadow">
            <div className="flex items-center justify-between mb-3">
                <h3 className="text-lg font-bold text-gray-900">{source.name}</h3>
                {source.homepageUrl && (
                    <a href={source.homepageUrl} target="_blank" rel="noopener noreferrer" className="text-blue-500 hover:text-blue-700">
                        <Globe size={18} />
                    </a>
                )}
            </div>

            <div className="flex items-center space-x-2 text-sm mb-2">
                <Shield size={16} className={credibilityColor} />
                <span className="font-semibold text-gray-700">Credibility:</span>
                <span className={`font-bold ${credibilityColor}`}>{source.credibilityScore}/10</span>
            </div>

            <div className="flex items-center space-x-2 text-sm mb-4">
                <span className="font-semibold text-gray-700">Bias Lean:</span>
                <span className="px-2 py-0.5 bg-gray-100 text-gray-700 rounded text-xs uppercase font-medium">
                    {source.biasCategory || 'Unknown'}
                </span>
            </div>

            <div className="text-xs text-gray-500">
                Language: <span className="uppercase">{source.language || 'EN'}</span>
            </div>
        </div>
    );
};

export default SourceCard;
