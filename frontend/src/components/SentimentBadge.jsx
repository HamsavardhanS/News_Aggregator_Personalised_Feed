const SentimentBadge = ({ sentiment, score }) => {
    let colorClass = 'bg-gray-100 text-gray-800';
    if (sentiment === 'POSITIVE') colorClass = 'bg-green-100 text-green-800';
    else if (sentiment === 'NEGATIVE') colorClass = 'bg-red-100 text-red-800';

    return (
        <span className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-medium ${colorClass}`}>
            {sentiment} {(score !== undefined) && <span className="ml-1 opacity-75">({score.toFixed(2)})</span>}
        </span>
    );
};

export default SentimentBadge;
