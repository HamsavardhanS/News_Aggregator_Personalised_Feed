import { createContext, useContext, useState, useEffect } from 'react';
import apiClient from '../api/apiClient';
import { useAuth } from './AuthContext';

const InteractionContext = createContext();

export const InteractionProvider = ({ children }) => {
    const { user } = useAuth();
    const [likedIds, setLikedIds] = useState(new Set());
    const [savedIds, setSavedIds] = useState(new Set());

    useEffect(() => {
        if (user) {
            refreshInteractions();
        } else {
            setLikedIds(new Set());
            setSavedIds(new Set());
        }
    }, [user]);

    const refreshInteractions = async () => {
        if (!user) return;
        try {
            const res = await apiClient.get('/interactions/ids', { params: { userId: user.id } });
            setLikedIds(new Set(res.data.liked));
            setSavedIds(new Set(res.data.saved));
        } catch (error) {
            console.error("Failed to fetch interactions", error);
        }
    };

    const isLiked = (id) => likedIds.has(id);
    const isSaved = (id) => savedIds.has(id);

    const toggleLocal = (type, id) => {
        if (type === 'LIKE') {
            const newSet = new Set(likedIds);
            if (newSet.has(id)) newSet.delete(id); else newSet.add(id);
            setLikedIds(newSet);
        } else {
            const newSet = new Set(savedIds);
            if (newSet.has(id)) newSet.delete(id); else newSet.add(id);
            setSavedIds(newSet);
        }
    };

    return (
        <InteractionContext.Provider value={{ isLiked, isSaved, toggleLocal, refreshInteractions }}>
            {children}
        </InteractionContext.Provider>
    );
};

export const useInteractions = () => useContext(InteractionContext);
