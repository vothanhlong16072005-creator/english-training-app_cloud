import React, { useState, useEffect, useRef } from "react";
import { api } from "../auth/apiClient";
import { getToken } from "../auth/authUtils";
import { X, Volume2, Bookmark, Check, BookmarkCheck, Loader2 } from "lucide-react";

export default function WordDictionaryPopup({ word, position, onClose }) {
  const [loading, setLoading] = useState(true);
  const [data, setData] = useState(null);
  const [saveStatus, setSaveStatus] = useState(null); // null | 'saving' | 'saved' | 'exists'
  const popupRef = useRef(null);
  const audioRef = useRef(null);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (popupRef.current && !popupRef.current.contains(event.target)) {
        onClose();
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, [onClose]);

  useEffect(() => {
    if (!word) return;

    const getPartOfSpeechVN = (pos) => {
      const map = {
        noun: "Danh từ",
        verb: "Động từ",
        adjective: "Tính từ",
        adverb: "Trạng từ",
        pronoun: "Đại từ",
        preposition: "Giới từ",
        conjunction: "Liên từ",
      };
      return map[pos?.toLowerCase()] || pos;
    };

    const fetchDictionary = async () => {
      setLoading(true);
      setData(null);
      setSaveStatus(null);

      const cleanWord = word.replace(/[^a-zA-Z]/g, "").toLowerCase();
      if (!cleanWord) {
        setLoading(false);
        return;
      }

      try {
        let mainTranslation = "Không tìm thấy nghĩa";
        try {
          const transRes = await fetch(
            `https://api.mymemory.translated.net/get?q=${cleanWord}&langpair=en|vi`
          );
          if (transRes.ok) {
            const transData = await transRes.json();
            mainTranslation = transData.responseData?.translatedText || mainTranslation;
          }
        } catch (e) {
          console.error("Translation Error", e);
        }

        let phonetics = [];
        let wordType = "";
        try {
          const dictRes = await fetch(`https://api.dictionaryapi.dev/api/v2/entries/en/${cleanWord}`);
          if (dictRes.ok) {
            const dictData = await dictRes.json();
            const entry = dictData[0];

            const bestAudio = (entry.phonetics || []).find((p) => p.audio)?.audio || "";
            const bestText = (entry.phonetics || []).find((p) => p.text)?.text || "";

            if (bestAudio || bestText) {
              phonetics = [{ text: bestText, audio: bestAudio }];
            }

            if (entry.meanings && entry.meanings.length > 0) {
              wordType = getPartOfSpeechVN(entry.meanings[0].partOfSpeech);
            }
          }
        } catch (e) {
          console.error("Dictionary API Error", e);
        }

        setData({
          word: cleanWord,
          phonetics,
          mainTranslation,
          wordType,
        });
      } catch {
        setData({ word: cleanWord, mainTranslation: "Lỗi kết nối", wordType: "" });
      } finally {
        setLoading(false);
      }
    };

    fetchDictionary();
  }, [word]);

  if (!word || !position) return null;

  let isBottom = false;
  if (position.top > window.innerHeight - 350) {
    isBottom = true;
  }

  let leftPos = position.left;
  let transformX = "translateX(-50%)";

  if (leftPos < 160) {
    leftPos = 16;
    transformX = "none";
  } else if (leftPos > window.innerWidth - 160) {
    leftPos = window.innerWidth - 16;
    transformX = "translateX(-100%)";
  }

  const popupStyle = {
    position: "fixed",
    top: isBottom ? "auto" : `${position.top + 25}px`,
    bottom: isBottom ? `${window.innerHeight - position.top + 10}px` : "auto",
    left: `${leftPos}px`,
    transform: transformX,
    zIndex: 9999,
  };

  const playAudio = (url) => {
    if (audioRef.current && url) {
      audioRef.current.src = url;
      audioRef.current.play().catch(() => {});
    }
  };

  return (
    <div
      ref={popupRef}
      style={popupStyle}
      className="bg-[var(--surface-bg)] text-[var(--text-primary)] rounded-2xl border border-[var(--border-strong)] p-5 w-80 max-h-[80vh] overflow-y-auto text-left shadow-2xl"
      onClick={(e) => e.stopPropagation()}
    >
      <div className="flex justify-between items-start mb-3">
        <h3 className="text-xl font-extrabold text-[var(--text-primary)] capitalize tracking-tight">
          {data?.word || word}
        </h3>
        <button
          type="button"
          onClick={onClose}
          aria-label="Close dictionary popup"
          className="text-[var(--text-muted)] bg-[var(--surface-bg-muted)] hover:text-[var(--text-primary)] rounded-lg w-7 h-7 flex items-center justify-center"
        >
          <X className="w-4 h-4" />
        </button>
      </div>

      {loading ? (
        <div className="py-8 flex flex-col items-center justify-center gap-2 text-[var(--text-muted)]">
          <Loader2 className="w-5 h-5 animate-spin text-[var(--accent-primary)]" />
          <span className="text-xs font-medium">Đang tra từ điển...</span>
        </div>
      ) : (
        <div className="space-y-3.5">
          {data?.phonetics?.length > 0 && (
            <div className="flex flex-wrap gap-2">
              {data.phonetics.map(
                (ph, i) =>
                  (ph.text || ph.audio) && (
                    <div
                      key={i}
                      className="inline-flex items-center gap-2 bg-[var(--surface-bg-muted)] px-2.5 py-1.5 rounded-lg border border-[var(--border-color)]"
                    >
                      {ph.audio && (
                        <button
                          type="button"
                          onClick={() => playAudio(ph.audio)}
                          className="text-[var(--accent-primary)] hover:text-[var(--accent-primary-hover)]"
                          title="Nghe phát âm"
                          aria-label="Listen pronunciation"
                        >
                          <Volume2 className="w-4 h-4" />
                        </button>
                      )}
                      {ph.text && (
                        <span className="font-mono-ipa text-xs text-[var(--text-secondary)] font-medium">
                          {ph.text}
                        </span>
                      )}
                    </div>
                  )
              )}
            </div>
          )}

          {/* Meaning Box */}
          <div className="bg-[var(--surface-bg-muted)] border border-[var(--border-color)] p-3.5 rounded-xl">
            <div className="flex justify-between items-center mb-1">
              <span className="text-[11px] uppercase font-bold text-[var(--text-muted)] tracking-wider">
                Nghĩa tiếng Việt
              </span>
              {data?.wordType && (
                <span className="text-[10px] uppercase font-bold bg-[var(--accent-soft)] text-[var(--accent-primary)] px-2 py-0.5 rounded-md">
                  {data.wordType}
                </span>
              )}
            </div>
            <p className="font-bold text-base text-[var(--text-primary)]">{data?.mainTranslation}</p>
          </div>

          {/* Save to Personal Deck */}
          {!loading && data && getToken() && (
            <button
              type="button"
              onClick={async () => {
                setSaveStatus("saving");
                try {
                  const res = await api.post("/api/user-vocabulary", {
                    word: data.word,
                    ipa: data.phonetics?.[0]?.text || "",
                    translation: data.mainTranslation,
                  });
                  const result = await res.json();
                  setSaveStatus(result.saved ? "saved" : "exists");
                } catch {
                  setSaveStatus(null);
                }
              }}
              disabled={saveStatus === "saving" || saveStatus === "saved" || saveStatus === "exists"}
              className={`w-full py-2.5 rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1.5 transition-colors ${
                saveStatus === "saved"
                  ? "bg-[var(--status-success-bg)] text-[var(--status-success)] cursor-default"
                  : saveStatus === "exists"
                    ? "bg-[var(--surface-bg-muted)] text-[var(--text-muted)] cursor-default"
                    : "bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white"
              }`}
            >
              {saveStatus === "saving" ? (
                <>
                  <Loader2 className="w-3.5 h-3.5 animate-spin" />
                  <span>Đang lưu...</span>
                </>
              ) : saveStatus === "saved" ? (
                <>
                  <Check className="w-3.5 h-3.5" />
                  <span>Đã lưu vào sổ</span>
                </>
              ) : saveStatus === "exists" ? (
                <>
                  <BookmarkCheck className="w-3.5 h-3.5" />
                  <span>Đã có trong sổ</span>
                </>
              ) : (
                <>
                  <Bookmark className="w-3.5 h-3.5" />
                  <span>Lưu vào sổ từ vựng</span>
                </>
              )}
            </button>
          )}
        </div>
      )}

      <audio ref={audioRef} className="hidden" />
    </div>
  );
}
