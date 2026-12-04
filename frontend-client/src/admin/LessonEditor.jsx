import React, { useState, useEffect } from "react";
import { api } from "../auth/apiClient";
import { Save, Trash2, Plus, X, Loader2 } from "lucide-react";

export default function LessonEditor({ initialLesson, onClose, onSaved }) {
  const isEdit = !!initialLesson?.id;

  const [lesson, setLesson] = useState({
    title: initialLesson?.title || "",
    description: initialLesson?.description || "",
    youtubeUrl: initialLesson?.youtubeUrl || "",
    videoId: initialLesson?.videoId || "",
  });

  const [sentences, setSentences] = useState([]);
  const [loading, setLoading] = useState(false);
  const [fetching, setFetching] = useState(isEdit);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!isEdit) return;
    const loadSentences = async () => {
      try {
        const res = await api.get(`/api/sentences/lesson/${initialLesson.id}`);
        if (res.ok) {
          const data = await res.json();
          setSentences(Array.isArray(data) ? data : []);
        }
      } catch (err) {
        console.error("Lỗi khi tải danh sách câu:", err);
      } finally {
        setFetching(false);
      }
    };
    loadSentences();
  }, [initialLesson, isEdit]);

  const handleLessonChange = (e) => {
    setLesson({ ...lesson, [e.target.name]: e.target.value });
  };

  const addSentence = () => {
    setSentences([
      ...sentences,
      {
        id: Date.now() * -1,
        content: "",
        translation: "",
        ipa: "",
        startTime: 0,
        endTime: 0,
        isNew: true,
      },
    ]);
  };

  const updateSentence = (index, field, value) => {
    const updated = [...sentences];
    updated[index] = { ...updated[index], [field]: value };
    setSentences(updated);
  };

  const removeSentence = (index) => {
    const updated = [...sentences];
    updated.splice(index, 1);
    setSentences(updated);
  };

  const handleSaveLessonInfo = async () => {
    setError("");
    setLoading(true);
    try {
      const lessonRes = isEdit
        ? await api.put(`/api/lessons/${initialLesson.id}`, lesson)
        : await api.post(`/api/lessons`, lesson);

      if (!lessonRes.ok) throw new Error("Không thể lưu thông tin bài học.");

      onSaved();
      if (!isEdit) onClose();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const saveSingleSentence = async (idx) => {
    const sen = sentences[idx];
    try {
      const payload = { ...sen, lessonId: initialLesson.id, orderIndex: idx };
      const res = sen.isNew
        ? await api.post(`/api/sentences`, payload)
        : await api.put(`/api/sentences/${sen.id}`, payload);

      if (!res.ok) throw new Error("Lưu câu thoại thất bại!");

      if (sen.isNew) {
        const savedData = await res.json();
        updateSentence(idx, "id", savedData.id);
        updateSentence(idx, "isNew", false);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const deleteSingleSentence = async (idx) => {
    const sen = sentences[idx];
    if (sen.isNew) {
      removeSentence(idx);
      return;
    }

    if (window.confirm("Bạn có chắc muốn xóa câu thoại này?")) {
      try {
        const res = await api.delete(`/api/sentences/${sen.id}`);
        if (!res.ok) throw new Error("Không thể xóa câu thoại!");
        removeSentence(idx);
      } catch (err) {
        setError(err.message);
      }
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex bg-black/55 backdrop-blur-sm sm:p-4 lg:p-8">
      <div className="bg-[var(--page-bg)] text-[var(--text-primary)] w-full h-full rounded-2xl shadow-2xl flex flex-col overflow-hidden border border-[var(--border-strong)]">
        {/* Top Bar */}
        <div className="bg-[var(--surface-bg)] px-6 py-4 border-b border-[var(--border-color)] flex items-center justify-between gap-4 shrink-0">
          <div>
            <h2 className="text-xl font-extrabold text-[var(--text-primary)]">
              {isEdit ? "Chỉnh sửa bài học" : "Tạo bài học mới"}
            </h2>
            <p className="font-mono-ipa text-xs text-[var(--text-muted)]">
              {isEdit ? `Lesson ID: #${initialLesson.id}` : "New YouTube Shadowing Lesson"}
            </p>
          </div>

          <div className="flex items-center gap-3">
            {error && (
              <span className="text-xs font-semibold text-[var(--status-danger)] bg-[var(--status-danger-bg)] px-3 py-1.5 rounded-lg">
                {error}
              </span>
            )}
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 text-sm font-semibold text-[var(--text-secondary)] hover:bg-[var(--surface-bg-muted)] rounded-xl inline-flex items-center gap-1.5"
            >
              <X className="w-4 h-4" />
              <span>Đóng</span>
            </button>
            <button
              type="button"
              onClick={handleSaveLessonInfo}
              disabled={loading}
              className="px-5 py-2 bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-sm font-bold rounded-xl inline-flex items-center gap-2 disabled:opacity-50"
            >
              {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
              <span>{loading ? "Đang lưu..." : "Lưu bài học"}</span>
            </button>
          </div>
        </div>

        {/* Split Editor */}
        <div className="flex flex-col lg:flex-row flex-1 overflow-hidden">
          {/* Left: Lesson Meta */}
          <div className="w-full lg:w-1/3 bg-[var(--surface-bg)] border-b lg:border-b-0 lg:border-r border-[var(--border-color)] p-6 overflow-y-auto">
            <h3 className="text-xs font-bold text-[var(--text-muted)] uppercase tracking-wider mb-5">
              Thông tin bài học
            </h3>

            <div className="space-y-4">
              <div>
                <label className="block text-xs font-bold text-[var(--text-secondary)] mb-1.5">
                  Tiêu đề
                </label>
                <input
                  name="title"
                  value={lesson.title}
                  onChange={handleLessonChange}
                  className="w-full px-3.5 py-2.5 bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] rounded-xl text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                  placeholder="Ví dụ: Ordering coffee in English"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-[var(--text-secondary)] mb-1.5">
                  Mô tả
                </label>
                <textarea
                  name="description"
                  value={lesson.description}
                  onChange={handleLessonChange}
                  rows={4}
                  className="w-full px-3.5 py-2.5 bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] rounded-xl text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)] resize-none"
                  placeholder="Mô tả ngắn gọn nội dung luyện tập..."
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-[var(--text-secondary)] mb-1.5">
                  YouTube URL
                </label>
                <input
                  name="youtubeUrl"
                  value={lesson.youtubeUrl}
                  onChange={handleLessonChange}
                  className="w-full px-3.5 py-2.5 bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] rounded-xl text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                  placeholder="https://www.youtube.com/watch?v=..."
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-[var(--text-secondary)] mb-1.5">
                  Video ID
                </label>
                <input
                  name="videoId"
                  value={lesson.videoId}
                  onChange={handleLessonChange}
                  className="font-mono-ipa w-full px-3.5 py-2.5 bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] rounded-xl text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                  placeholder="dQw4w9WgXcQ"
                />
              </div>
            </div>
          </div>

          {/* Right: Sentences */}
          <div className="flex-1 p-6 overflow-y-auto flex flex-col">
            <div className="flex items-center justify-between mb-5">
              <h3 className="text-xs font-bold text-[var(--text-muted)] uppercase tracking-wider">
                Danh sách câu thoại
              </h3>
              <span className="font-mono-ipa text-xs font-bold bg-[var(--surface-bg-muted)] text-[var(--text-secondary)] px-3 py-1 rounded-md border border-[var(--border-color)]">
                {sentences.length} câu
              </span>
            </div>

            {fetching ? (
              <div className="py-16 flex items-center justify-center gap-2 text-sm text-[var(--text-muted)]">
                <Loader2 className="w-4 h-4 animate-spin" />
                <span>Đang tải danh sách câu thoại...</span>
              </div>
            ) : (
              <div className="space-y-3 flex-1">
                {sentences.map((sen, idx) => (
                  <div
                    key={sen.id}
                    className="editorial-card p-4 rounded-xl flex gap-3 items-start"
                  >
                    <div className="font-mono-ipa w-7 h-7 shrink-0 bg-[var(--accent-soft)] text-[var(--accent-primary)] font-bold rounded-lg flex items-center justify-center text-xs">
                      {idx + 1}
                    </div>

                    <div className="flex-1 space-y-2.5">
                      <div className="flex flex-col sm:flex-row gap-2.5">
                        <input
                          value={sen.content}
                          onChange={(e) => updateSentence(idx, "content", e.target.value)}
                          placeholder="Câu tiếng Anh..."
                          className="flex-1 px-3 py-2 bg-[var(--surface-bg-muted)] border border-[var(--border-color)] rounded-lg text-sm text-[var(--text-primary)] focus:ring-2 focus:ring-[var(--accent-primary)] outline-none"
                        />
                        <input
                          value={sen.ipa || ""}
                          onChange={(e) => updateSentence(idx, "ipa", e.target.value)}
                          placeholder="Phiên âm IPA"
                          className="sm:w-1/3 px-3 py-2 bg-[var(--surface-bg-muted)] border border-[var(--border-color)] rounded-lg text-sm text-[var(--text-secondary)] font-mono-ipa focus:ring-2 focus:ring-[var(--accent-primary)] outline-none"
                        />
                      </div>
                      <div className="flex flex-col sm:flex-row gap-2.5">
                        <input
                          value={sen.translation || ""}
                          onChange={(e) => updateSentence(idx, "translation", e.target.value)}
                          placeholder="Nghĩa tiếng Việt..."
                          className="flex-1 px-3 py-2 bg-[var(--surface-bg-muted)] border border-[var(--border-color)] rounded-lg text-sm text-[var(--text-secondary)] focus:ring-2 focus:ring-[var(--accent-primary)] outline-none"
                        />
                        <div className="sm:w-1/3 flex items-center gap-2">
                          <input
                            type="number"
                            value={sen.startTime}
                            onChange={(e) => updateSentence(idx, "startTime", e.target.value)}
                            placeholder="Start"
                            className="font-mono-ipa w-1/2 px-2.5 py-2 bg-[var(--surface-bg-muted)] border border-[var(--border-color)] rounded-lg text-xs text-center outline-none"
                          />
                          <span className="text-[var(--text-muted)]">-</span>
                          <input
                            type="number"
                            value={sen.endTime}
                            onChange={(e) => updateSentence(idx, "endTime", e.target.value)}
                            placeholder="End"
                            className="font-mono-ipa w-1/2 px-2.5 py-2 bg-[var(--surface-bg-muted)] border border-[var(--border-color)] rounded-lg text-xs text-center outline-none"
                          />
                        </div>
                      </div>
                    </div>

                    <div className="flex flex-col gap-1.5 shrink-0">
                      <button
                        type="button"
                        onClick={() => saveSingleSentence(idx)}
                        className="w-8 h-8 flex items-center justify-center text-[var(--status-success)] bg-[var(--status-success-bg)] hover:opacity-80 rounded-lg"
                        title="Lưu câu này"
                        aria-label="Save sentence"
                      >
                        <Save className="w-4 h-4" />
                      </button>
                      <button
                        type="button"
                        onClick={() => deleteSingleSentence(idx)}
                        className="w-8 h-8 flex items-center justify-center text-[var(--status-danger)] bg-[var(--status-danger-bg)] hover:opacity-80 rounded-lg"
                        title="Xóa câu này"
                        aria-label="Delete sentence"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  </div>
                ))}

                {sentences.length === 0 && (
                  <div className="text-center py-10 text-sm text-[var(--text-muted)]">
                    Chưa có câu thoại nào.
                  </div>
                )}
              </div>
            )}

            {isEdit && (
              <div className="pt-4 mt-4 border-t border-[var(--border-color)]">
                <button
                  type="button"
                  onClick={addSentence}
                  className="w-full py-3 bg-[var(--surface-bg)] border border-[var(--border-strong)] text-[var(--text-primary)] font-semibold text-sm rounded-xl hover:bg-[var(--surface-bg-muted)] inline-flex items-center justify-center gap-2"
                >
                  <Plus className="w-4 h-4" />
                  <span>Thêm câu thoại mới</span>
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
