import React from "react";

export default function ClickableSentence({ text, onWordClick }) {
  if (!text) return null;

  const parts = text.split(/(\b[a-zA-Z']+\b)/g);

  return (
    <span>
      {parts.map((part, index) => {
        if (/^[a-zA-Z']+$/.test(part)) {
          return (
            <span
              key={index}
              onClick={(e) => {
                e.stopPropagation();
                if (onWordClick) {
                  onWordClick(part, e);
                }
              }}
              className="cursor-pointer hover:bg-[var(--accent-soft)] hover:text-[var(--accent-primary)] rounded px-0.5 -mx-0.5 transition-colors"
            >
              {part}
            </span>
          );
        }
        return <span key={index}>{part}</span>;
      })}
    </span>
  );
}
