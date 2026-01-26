const BiasMeter = ({ biasScore, biasCategory }) => {
    // Backend sends 0.0-1.0 via API (AnalysisController -> BiasResponseDTO)
    // We convert to 0-100 for display
    const rawScore = biasScore ?? 0;
    const percentage = Math.min(Math.max(rawScore * 100, 0), 100);

    let color = 'bg-blue-500';
    if (percentage > 70) color = 'bg-red-500';
    else if (percentage > 40) color = 'bg-yellow-500';

    return (
        <div className="w-full max-w-[150px]">
            <div className="flex justify-between items-center mb-1">
                <span className="text-[10px] uppercase text-gray-500 font-semibold">Bias Score</span>
                <span className="text-[10px] text-gray-700 font-bold">
                    {Math.round(percentage)}%
                    <span className="font-normal text-gray-500 ml-1">({biasCategory || 'Unknown'})</span>
                </span>
            </div>
            <div className="w-full bg-gray-200 rounded-full h-2">
                <div
                    className={`${color} h-2 rounded-full transition-all duration-500 ease-out`}
                    style={{ width: `${percentage}%` }}
                ></div>
            </div>
        </div>
    );
};

export default BiasMeter;
