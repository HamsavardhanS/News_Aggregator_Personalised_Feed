import { useEffect, useState } from 'react';

const LaunchScreen = ({ onComplete }) => {
    const [fade, setFade] = useState(false);

    useEffect(() => {
        // Trigger fade out slightly before unmount
        const timer = setTimeout(() => {
            setFade(true);
        }, 2500);
        return () => clearTimeout(timer);
    }, []);

    return (
        <div className={`fixed inset-0 z-50 flex flex-col items-center justify-center bg-slate-900 transition-opacity duration-500 ${fade ? 'opacity-0' : 'opacity-100'}`}>
            <div className="relative flex items-center justify-center">
                {/* Pulse Effect */}
                <div className="absolute w-32 h-32 bg-blue-500/20 rounded-full animate-ping"></div>
                <div className="absolute w-24 h-24 bg-blue-500/40 rounded-full animate-pulse"></div>

                {/* Logo Box */}
                <div className="relative w-20 h-20 bg-blue-600 rounded-2xl flex items-center justify-center shadow-2xl shadow-blue-900/50">
                    <span className="text-4xl font-bold text-white">N</span>
                </div>
            </div>

            <h1 className="mt-8 text-3xl font-bold text-white tracking-widest animate-pulse">
                NeoHack
            </h1>
            <p className="mt-2 text-blue-400 font-medium tracking-wide text-sm opacity-80">
                User Personalized News Aggregator
            </p>
        </div>
    );
};

export default LaunchScreen;
