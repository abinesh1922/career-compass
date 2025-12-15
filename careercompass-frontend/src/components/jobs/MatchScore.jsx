const MatchScore = ({ score, breakdown }) => {
    const getColor = (score) => {
        if (score >= 75) return 'text-green-600 bg-green-100';
        if (score >= 50) return 'text-yellow-600 bg-yellow-100';
        return 'text-red-600 bg-red-100';
    };
    const getColorRing = (score) => {
        if (score >= 75) return 'text-green-600';
        if (score >= 50) return 'text-yellow-600';
        return 'text-red-600';
    };
    return (
        <div className="relative inline-flex items-center group">
            {/* Circular Progress */}
            <div className="flex items-center justify-center">
                <svg className="transform -rotate-90 w-16 h-16">
                    <circle
                        cx="32"
                        cy="32"
                        r="28"
                        stroke="currentColor"
                        strokeWidth="4"
                        fill="none"
                        className="text-gray-200"
                    />
                    <circle
                        cx="32"
                        cy="32"
                        r="28"
                        stroke="currentColor"
                        strokeWidth="4"
                        fill="none"
                        strokeDasharray={2 * Math.PI * 28}
                        strokeDashoffset={2 * Math.PI * 28 * (1 - score / 100)}
                        className={getColorRing(score)}
                        strokeLinecap="round"
                    />
                </svg>
                <span className={`absolute text-sm font-bold ${getColor(score).split(' ')[0]}`}>
                    {Math.round(score)}%
                </span>
            </div>
            {/* Tooltip */}
            {breakdown && (
                <div className="absolute bottom-full left-1/2 transform -translate-x-1/2 mb-2 hidden group-hover:block z-10">
                    <div className="bg-gray-900 text-white text-xs rounded-lg py-2 px-3 whitespace-nowrap">
                        <div className="font-semibold mb-1">Match Breakdown:</div>
                        <div>Skills: {breakdown.skillsScore?.toFixed(0)}%</div>
                        <div>Experience: {breakdown.experienceScore?.toFixed(0)}%</div>
                        <div>Other: {breakdown.otherScore?.toFixed(0)}%</div>
                    </div>
                </div>
            )}
        </div>
    );
};
export default MatchScore;