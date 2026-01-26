import React from 'react';
import { useTranslation } from 'react-i18next';
import { Globe } from 'lucide-react';

const LanguageSwitcher = () => {
    const { i18n } = useTranslation();

    const changeLanguage = (lng) => {
        i18n.changeLanguage(lng);
        // Reload page to force API Client update? Or allow Context to handle it.
        // For smoother UX, context should update, but simple reload ensures cleanliness for MVP
        // window.location.reload(); 
        // Actually i18next updates components. apiClient just needs to read from i18n.language
    };

    return (
        <div className="relative group">
            <button className="flex items-center text-gray-600 dark:text-gray-300 hover:text-blue-600 dark:hover:text-blue-400">
                <Globe size={20} />
                <span className="ml-1 uppercase text-sm font-bold">{i18n.language ? i18n.language.split('-')[0] : 'EN'}</span>
            </button>
            <div className="absolute right-0 mt-2 w-32 bg-white dark:bg-slate-800 rounded-md shadow-lg border border-gray-100 dark:border-gray-700 hidden group-hover:block z-50">
                <button onClick={() => changeLanguage('en')} className="block w-full text-left px-4 py-2 text-sm hover:bg-gray-100 dark:hover:bg-slate-700 text-gray-700 dark:text-gray-200">
                    English
                </button>
                <button onClick={() => changeLanguage('ta')} className="block w-full text-left px-4 py-2 text-sm hover:bg-gray-100 dark:hover:bg-slate-700 text-gray-700 dark:text-gray-200">
                    தமிழ் (Tamil)
                </button>
                <button onClick={() => changeLanguage('hi')} className="block w-full text-left px-4 py-2 text-sm hover:bg-gray-100 dark:hover:bg-slate-700 text-gray-700 dark:text-gray-200">
                    हिंदी (Hindi)
                </button>
            </div>
        </div>
    );
};

export default LanguageSwitcher;
