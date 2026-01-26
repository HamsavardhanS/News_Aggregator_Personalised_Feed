import { Loader2 } from 'lucide-react';

const Loader = () => {
    return (
        <div className="flex items-center justify-center p-8">
            <Loader2 className="w-8 h-8 animate-spin text-blue-600" />
        </div>
    );
};

export default Loader;
