import React from 'react';
import { Layers, X, Plus } from 'lucide-react';

interface SkillsManagerProps {
  skillsList: string[];
  newSkill: string;
  onNewSkillChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
  onAddSkill: () => void;
  onRemoveSkill: (index: number) => void;
}

export default function SkillsManager({ skillsList, newSkill, onNewSkillChange, onAddSkill, onRemoveSkill }: SkillsManagerProps) {
  return (
    <div className="card-flat p-6 h-full">
      <h2 className="text-base font-semibold text-gray-900 mb-1 flex items-center gap-2"
          style={{ fontFamily: 'Poppins, sans-serif' }}>
        <Layers className="w-5 h-5" style={{ color: 'var(--color-blue)' }} />
        Skills
      </h2>
      <p className="text-xs mb-4" style={{ color: 'var(--text-muted)' }}>Matched semantically to job requirements</p>
      <div className="flex flex-wrap gap-2 mb-4">
        {skillsList.map((s, i) => (
          <span key={i} className="badge badge-blue flex items-center gap-1 cursor-pointer"
                style={{ padding: '0.3rem 0.6rem' }}
                onClick={() => onRemoveSkill(i)}>
            {s} <X className="w-2.5 h-2.5" />
          </span>
        ))}
        {skillsList.length === 0 && (
          <p className="text-xs italic" style={{ color: 'var(--text-muted)' }}>
            Upload a CV to auto-extract skills, or add manually.
          </p>
        )}
      </div>
      <div className="flex gap-2">
        <input value={newSkill} onChange={onNewSkillChange}
               onKeyDown={e => e.key === 'Enter' && (e.preventDefault(), onAddSkill())}
               className="input-field text-xs py-2" placeholder="Add skill..." />
        <button type="button" onClick={onAddSkill} className="btn-ghost px-3 py-2 text-xs shrink-0">
          <Plus className="w-4 h-4" />
        </button>
      </div>
    </div>
  );
}
