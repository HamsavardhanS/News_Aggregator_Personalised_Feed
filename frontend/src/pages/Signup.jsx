import { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate, Link } from 'react-router-dom';
import { UserPlus, ArrowRight, Check } from 'lucide-react';

const Signup = () => {
    const { signup } = useAuth();
    const navigate = useNavigate();
    const [step, setStep] = useState(1);
    const [formData, setFormData] = useState({
        name: '',
        email: '',
        password: '',
        preferredSentiment: 'NEUTRAL',
        preferredCategories: [],
        maxBias: 0.5
    });
    const [error, setError] = useState('');

    const categories = ['Technology', 'Business', 'Politics', 'Science', 'Health', 'Sports', 'Entertainment'];

    const handleCategoryToggle = (cat) => {
        setFormData(prev => {
            if (prev.preferredCategories.includes(cat)) {
                return { ...prev, preferredCategories: prev.preferredCategories.filter(c => c !== cat) };
            } else {
                return { ...prev, preferredCategories: [...prev.preferredCategories, cat] };
            }
        });
    };

    const handleSubmit = async () => {
        const res = await signup(formData);
        if (res.success) {
            navigate('/');
        } else {
            setError(res.message);
        }
    };

    return (
        <div className="min-h-screen flex items-center justify-center bg-gray-50 px-4 py-8">
            <div className="max-w-lg w-full bg-white p-8 rounded-xl shadow-md">

                {/* Progress Bar */}
                <div className="flex mb-8 items-center justify-center space-x-2">
                    <div className={`h-2 w-1/2 rounded-full ${step >= 1 ? 'bg-blue-600' : 'bg-gray-200'}`}></div>
                    <div className={`h-2 w-1/2 rounded-full ${step >= 2 ? 'bg-blue-600' : 'bg-gray-200'}`}></div>
                </div>

                <h2 className="text-2xl font-bold text-center text-gray-900 mb-2">
                    {step === 1 ? 'Create Account' : 'Customize Your Feed'}
                </h2>
                <p className="text-center text-gray-500 mb-8 text-sm">
                    {step === 1 ? 'Start your journey to balanced news.' : 'Tell us what you want to see.'}
                </p>

                {error && <div className="bg-red-50 text-red-600 p-3 rounded mb-4 text-sm">{error}</div>}

                {step === 1 && (
                    <div className="space-y-6">
                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
                            <input
                                type="text" required
                                className="w-full p-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
                                value={formData.name}
                                onChange={e => setFormData({ ...formData, name: e.target.value })}
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                            <input
                                type="email" required
                                className="w-full p-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
                                value={formData.email}
                                onChange={e => setFormData({ ...formData, email: e.target.value })}
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">Password</label>
                            <input
                                type="password" required
                                className="w-full p-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
                                value={formData.password}
                                onChange={e => setFormData({ ...formData, password: e.target.value })}
                            />
                        </div>
                        <button
                            onClick={() => setStep(2)}
                            disabled={!formData.name || !formData.email || !formData.password}
                            className="w-full flex items-center justify-center bg-blue-600 text-white py-2.5 rounded-lg hover:bg-blue-700 font-medium transition disabled:bg-blue-300"
                        >
                            Next Step <ArrowRight size={16} className="ml-2" />
                        </button>
                        <p className="mt-4 text-center text-sm text-gray-600">
                            Already have an account? <Link to="/login" className="text-blue-600 font-semibold hover:underline">Log in</Link>
                        </p>
                    </div>
                )}

                {step === 2 && (
                    <div className="space-y-6">
                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-3">Preferred Categories</label>
                            <div className="flex flex-wrap gap-2">
                                {categories.map(cat => (
                                    <button
                                        key={cat}
                                        onClick={() => handleCategoryToggle(cat)}
                                        className={`px-3 py-1.5 rounded-full text-xs font-semibold border transition ${formData.preferredCategories.includes(cat)
                                                ? 'bg-blue-100 border-blue-200 text-blue-700'
                                                : 'bg-gray-50 border-gray-200 text-gray-600 hover:bg-gray-100'
                                            }`}
                                    >
                                        {cat} {formData.preferredCategories.includes(cat) && '✓'}
                                    </button>
                                ))}
                            </div>
                        </div>

                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">Sentiment Preference</label>
                            <select
                                className="w-full p-2.5 border border-gray-300 rounded-lg bg-white"
                                value={formData.preferredSentiment}
                                onChange={e => setFormData({ ...formData, preferredSentiment: e.target.value })}
                            >
                                <option value="POSITIVE">Positive / Uplifting Only</option>
                                <option value="NEUTRAL">Neutral / Balanced</option>
                                <option value="NEGATIVE">No Filter (Show All)</option>
                            </select>
                        </div>

                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">Max Bias Tolerance ({formData.maxBias})</label>
                            <input
                                type="range" min="0" max="1" step="0.1"
                                className="w-full"
                                value={formData.maxBias}
                                onChange={e => setFormData({ ...formData, maxBias: parseFloat(e.target.value) })}
                            />
                            <p className="text-xs text-gray-500 mt-1">Lower value means you only want highly neutral sources.</p>
                        </div>

                        <div className="flex space-x-3">
                            <button
                                onClick={() => setStep(1)}
                                className="flex-1 py-2.5 border border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50"
                            >
                                Back
                            </button>
                            <button
                                onClick={handleSubmit}
                                className="flex-1 bg-green-600 text-white py-2.5 rounded-lg hover:bg-green-700 font-medium transition"
                            >
                                Complete Signup
                            </button>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
};

export default Signup;
