import { useState, useEffect, useRef } from "react";
import * as XLSX from "xlsx";
import { api } from "../auth/apiClient";
import { useNavigate } from "react-router-dom";
import { getUser } from "../auth/authUtils";
import {
  BookOpen,
  Plus,
  Pencil,
  Trash2,
  Download,
  Upload,
  Check,
  ArrowLeft,
  FolderOpen,
} from "lucide-react";

function TopicForm({ initial, onSave, onCancel }) {
  const [name, setName] = useState(initial?.name || "");
  const [icon, setIcon] = useState(initial?.icon || "book");
  const [description, setDescription] = useState(initial?.description || "");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!name.trim()) return;
    setLoading(true);
    try {
      const payload = { name: name.trim(), icon, description };
      const res = initial?.id
        ? await api.put(`/api/topics/${initial.id}`, payload)
        : await api.post("/api/topics", payload);
      const data = await res.json();
      onSave(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] rounded-xl p-4 mb-4 space-y-2.5"
    >
      <div className="flex gap-2">
        <input
          value={icon}
          onChange={(e) => setIcon(e.target.value)}
          className="w-20 text-center text-xs font-mono-ipa border border-[var(--border-strong)] bg-[var(--surface-bg)] rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
          placeholder="tag"
        />
        <input
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Tên chủ đề..."
          className="flex-1 border border-[var(--border-strong)] bg-[var(--surface-bg)] rounded-lg px-3 py-2 text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
          required
        />
      </div>
      <input
        value={description}
        onChange={(e) => setDescription(e.target.value)}
        placeholder="Mô tả ngắn (tùy chọn)"
        className="w-full border border-[var(--border-strong)] bg-[var(--surface-bg)] rounded-lg px-3 py-2 text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
      />
      <div className="flex gap-2">
        <button
          type="submit"
          disabled={loading}
          className="flex-1 py-2 bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-xs font-bold rounded-lg disabled:opacity-60"
        >
          {loading ? "Đang lưu..." : initial?.id ? "Cập nhật" : "Tạo chủ đề"}
        </button>
        <button
          type="button"
          onClick={onCancel}
          className="px-4 py-2 bg-[var(--surface-bg)] border border-[var(--border-color)] text-[var(--text-secondary)] text-xs font-semibold rounded-lg"
        >
          Hủy
        </button>
      </div>
    </form>
  );
}

function VocabForm({ topicId, initial, onSave, onCancel }) {
  const [word, setWord] = useState(initial?.word || "");
  const [ipa, setIpa] = useState(initial?.ipa || "");
  const [translation, setTranslation] = useState(initial?.translation || "");
  const [example, setExample] = useState(initial?.example || "");
  const [exampleTranslation, setExampleTranslation] = useState(
    initial?.exampleTranslation || ""
  );
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!word.trim() || !translation.trim()) return;
    setLoading(true);
    const payload = {
      word: word.trim(),
      ipa,
      translation: translation.trim(),
      example,
      exampleTranslation,
    };
    try {
      const res = initial?.id
        ? await api.put(`/api/vocabularies/${initial.id}`, payload)
        : await api.post(`/api/topics/${topicId}/vocabularies`, payload);
      onSave(await res.json());
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] rounded-xl p-4 mb-3 space-y-2.5"
    >
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
        <input
          value={word}
          onChange={(e) => setWord(e.target.value)}
          placeholder="Từ tiếng Anh *"
          className="border border-[var(--border-strong)] bg-[var(--surface-bg)] rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
          required
        />
        <input
          value={ipa}
          onChange={(e) => setIpa(e.target.value)}
          placeholder="Phiên âm /ˈwɜːrd/"
          className="font-mono-ipa border border-[var(--border-strong)] bg-[var(--surface-bg)] rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
        />
      </div>
      <input
        value={translation}
        onChange={(e) => setTranslation(e.target.value)}
        placeholder="Nghĩa tiếng Việt *"
        className="w-full border border-[var(--border-strong)] bg-[var(--surface-bg)] rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
        required
      />
      <input
        value={example}
        onChange={(e) => setExample(e.target.value)}
        placeholder="Câu ví dụ (tùy chọn)"
        className="w-full border border-[var(--border-strong)] bg-[var(--surface-bg)] rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
      />
      <input
        value={exampleTranslation}
        onChange={(e) => setExampleTranslation(e.target.value)}
        placeholder="Nghĩa câu ví dụ (tùy chọn)"
        className="w-full border border-[var(--border-strong)] bg-[var(--surface-bg)] rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
      />
      <div className="flex gap-2">
        <button
          type="submit"
          disabled={loading}
          className="flex-1 py-2 bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-xs font-bold rounded-lg disabled:opacity-60"
        >
          {loading ? "Đang lưu..." : initial?.id ? "Cập nhật" : "Thêm từ"}
        </button>
        <button
          type="button"
          onClick={onCancel}
          className="px-4 py-2 bg-[var(--surface-bg)] border border-[var(--border-color)] text-[var(--text-secondary)] text-xs font-semibold rounded-lg"
        >
          Hủy
        </button>
      </div>
    </form>
  );
}

function ImportPreview({ rows, onConfirm, onCancel, loading }) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
      <div className="editorial-card rounded-2xl shadow-2xl w-full max-w-3xl max-h-[80vh] flex flex-col">
        <div className="p-5 border-b border-[var(--border-color)]">
          <h3 className="text-lg font-bold text-[var(--text-primary)]">Xem trước dữ liệu Import</h3>
          <p className="text-sm text-[var(--text-secondary)] mt-0.5">
            {rows.length} từ sẽ được thêm vào chủ đề này
          </p>
        </div>
        <div className="overflow-auto flex-1 p-4">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-[var(--text-muted)] uppercase tracking-wider border-b border-[var(--border-color)]">
                <th className="py-2 px-3">Từ</th>
                <th className="py-2 px-3">IPA</th>
                <th className="py-2 px-3">Nghĩa</th>
                <th className="py-2 px-3">Ví dụ</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((row, i) => (
                <tr key={i} className="border-b border-[var(--border-color)]/50">
                  <td className="py-2 px-3 font-semibold text-[var(--text-primary)]">{row.word}</td>
                  <td className="py-2 px-3 text-[var(--text-muted)] font-mono-ipa text-xs">
                    {row.ipa}
                  </td>
                  <td className="py-2 px-3 text-[var(--accent-primary)] font-medium">
                    {row.translation}
                  </td>
                  <td className="py-2 px-3 text-[var(--text-secondary)] italic text-xs">
                    {row.example}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <div className="p-5 border-t border-[var(--border-color)] flex gap-3">
          <button
            type="button"
            onClick={onCancel}
            className="flex-1 py-2.5 border border-[var(--border-strong)] text-[var(--text-secondary)] rounded-xl hover:bg-[var(--surface-bg-muted)] text-sm font-semibold"
          >
            Hủy
          </button>
          <button
            type="button"
            onClick={onConfirm}
            disabled={loading}
            className="flex-1 py-2.5 bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white rounded-xl text-sm font-bold inline-flex items-center justify-center gap-2 disabled:opacity-60"
          >
            <Check className="w-4 h-4" />
            <span>{loading ? "Đang import..." : `Xác nhận import ${rows.length} từ`}</span>
          </button>
        </div>
      </div>
    </div>
  );
}

export default function VocabularyManager() {
  const navigate = useNavigate();
  const user = getUser();

  useEffect(() => {
    if (!user || user.role !== "ADMIN") {
      navigate("/");
    }
  }, [user, navigate]);

  const [topics, setTopics] = useState([]);
  const [selectedTopic, setSelectedTopic] = useState(null);
  const [words, setWords] = useState([]);
  const [showTopicForm, setShowTopicForm] = useState(false);
  const [editingTopic, setEditingTopic] = useState(null);
  const [showVocabForm, setShowVocabForm] = useState(false);
  const [editingVocab, setEditingVocab] = useState(null);
  const [importRows, setImportRows] = useState(null);
  const [importLoading, setImportLoading] = useState(false);
  const [toast, setToast] = useState("");
  const fileRef = useRef();

  const showToast = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(""), 2500);
  };

  const loadTopics = async () => {
    const res = await api.get("/api/topics");
    const data = await res.json();
    setTopics(Array.isArray(data) ? data : []);
  };

  const loadWords = async (topic) => {
    setSelectedTopic(topic);
    const res = await api.get(`/api/topics/${topic.id}/vocabularies`);
    const data = await res.json();
    setWords(Array.isArray(data) ? data : []);
  };

  useEffect(() => {
    loadTopics();
  }, []);

  const handleTopicSaved = () => {
    setShowTopicForm(false);
    setEditingTopic(null);
    loadTopics();
    showToast("Đã lưu chủ đề thành công.");
  };

  const handleDeleteTopic = async (topic) => {
    if (!confirm(`Xóa chủ đề "${topic.name}" và toàn bộ từ vựng bên trong?`)) return;
    await api.delete(`/api/topics/${topic.id}`);
    if (selectedTopic?.id === topic.id) {
      setSelectedTopic(null);
      setWords([]);
    }
    loadTopics();
    showToast("Đã xóa chủ đề.");
  };

  const handleVocabSaved = () => {
    setShowVocabForm(false);
    setEditingVocab(null);
    if (selectedTopic) loadWords(selectedTopic);
    showToast("Đã lưu từ vựng.");
  };

  const handleDeleteVocab = async (vocab) => {
    if (!confirm(`Xóa từ "${vocab.word}"?`)) return;
    await api.delete(`/api/vocabularies/${vocab.id}`);
    setWords(words.filter((w) => w.id !== vocab.id));
    showToast("Đã xóa từ vựng.");
  };

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (evt) => {
      const wb = XLSX.read(evt.target.result, { type: "binary" });
      const ws = wb.Sheets[wb.SheetNames[0]];
      const rows = XLSX.utils.sheet_to_json(ws, { header: 1 });
      const dataRows = rows.filter((r, i) => {
        if (i === 0 && typeof r[0] === "string" && r[0].toLowerCase() === "word") return false;
        return r[0];
      });
      const parsed = dataRows
        .map((r) => ({
          word: String(r[0] || "").trim(),
          ipa: String(r[1] || "").trim(),
          translation: String(r[2] || "").trim(),
          example: String(r[3] || "").trim(),
          exampleTranslation: String(r[4] || "").trim(),
        }))
        .filter((r) => r.word && r.translation);
      setImportRows(parsed);
    };
    reader.readAsBinaryString(file);
    e.target.value = "";
  };

  const handleConfirmImport = async () => {
    if (!selectedTopic || !importRows) return;
    setImportLoading(true);
    try {
      await api.post(`/api/topics/${selectedTopic.id}/vocabularies/batch`, importRows);
      setImportRows(null);
      loadWords(selectedTopic);
      loadTopics();
      showToast(`Đã import ${importRows.length} từ thành công.`);
    } catch (err) {
      console.error(err);
    } finally {
      setImportLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[var(--page-bg)] text-[var(--text-primary)] p-4 lg:p-8 max-w-7xl mx-auto">
      {toast && (
        <div className="fixed top-20 right-6 z-50 bg-[var(--cta-ink)] text-[var(--cta-ink-text)] px-4 py-2.5 rounded-xl shadow-lg text-xs font-bold inline-flex items-center gap-2">
          <Check className="w-4 h-4 text-[var(--status-success)]" />
          <span>{toast}</span>
        </div>
      )}

      {importRows && (
        <ImportPreview
          rows={importRows}
          loading={importLoading}
          onConfirm={handleConfirmImport}
          onCancel={() => setImportRows(null)}
        />
      )}

      <div className="mb-8 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <button
            type="button"
            onClick={() => navigate("/admin")}
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-[var(--text-secondary)] hover:text-[var(--text-primary)] mb-2"
          >
            <ArrowLeft className="w-3.5 h-3.5" />
            <span>Quay lại Quản lý bài học</span>
          </button>
          <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight flex items-center gap-2.5">
            <BookOpen className="w-7 h-7 text-[var(--accent-primary)]" />
            <span>Quản Lý Từ Vựng</span>
          </h1>
          <p className="text-[var(--text-secondary)] mt-1 text-sm">
            Tạo chủ đề, thêm từ thủ công hoặc import hàng loạt từ Excel
          </p>
        </div>
      </div>

      <div className="flex flex-col lg:flex-row gap-6">
        {/* Left: Topics */}
        <div className="w-full lg:w-80 shrink-0 space-y-4">
          <div className="editorial-card rounded-2xl overflow-hidden">
            <div className="p-4 border-b border-[var(--border-color)] flex items-center justify-between">
              <h2 className="font-bold text-sm text-[var(--text-primary)]">Chủ đề</h2>
              <button
                type="button"
                onClick={() => {
                  setEditingTopic(null);
                  setShowTopicForm(!showTopicForm);
                }}
                aria-label="Add topic"
                className="w-8 h-8 flex items-center justify-center bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white rounded-lg"
              >
                <Plus className="w-4 h-4" />
              </button>
            </div>

            <div className="p-4">
              {showTopicForm && !editingTopic && (
                <TopicForm
                  onSave={handleTopicSaved}
                  onCancel={() => setShowTopicForm(false)}
                />
              )}

              {topics.length === 0 ? (
                <p className="text-center text-[var(--text-muted)] text-sm py-8">
                  Chưa có chủ đề nào
                </p>
              ) : (
                <div className="space-y-1.5">
                  {topics.map((topic) => (
                    <div key={topic.id}>
                      {editingTopic?.id === topic.id ? (
                        <TopicForm
                          initial={topic}
                          onSave={handleTopicSaved}
                          onCancel={() => setEditingTopic(null)}
                        />
                      ) : (
                        <div
                          onClick={() => {
                            loadWords(topic);
                            setShowVocabForm(false);
                            setEditingVocab(null);
                          }}
                          className={`flex items-center gap-3 p-3 rounded-xl cursor-pointer transition-colors group ${
                            selectedTopic?.id === topic.id
                              ? "bg-[var(--accent-soft)] border border-[var(--accent-primary)]/30"
                              : "hover:bg-[var(--surface-bg-muted)] border border-transparent"
                          }`}
                        >
                          <div className="w-8 h-8 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-color)] flex items-center justify-center text-[var(--accent-primary)] shrink-0">
                            <FolderOpen className="w-4 h-4" />
                          </div>
                          <div className="flex-1 min-w-0">
                            <p className="font-semibold text-[var(--text-primary)] text-sm truncate">
                              {topic.name}
                            </p>
                            <p className="font-mono-ipa text-xs text-[var(--text-muted)]">
                              {topic.wordCount} từ
                            </p>
                          </div>
                          <div className="flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                setEditingTopic(topic);
                                setShowTopicForm(false);
                              }}
                              aria-label="Edit topic"
                              className="w-7 h-7 text-[var(--accent-primary)] hover:bg-[var(--accent-soft)] rounded-lg flex items-center justify-center"
                            >
                              <Pencil className="w-3.5 h-3.5" />
                            </button>
                            <button
                              type="button"
                              onClick={(e) => {
                                e.stopPropagation();
                                handleDeleteTopic(topic);
                              }}
                              aria-label="Delete topic"
                              className="w-7 h-7 text-[var(--status-danger)] hover:bg-[var(--status-danger-bg)] rounded-lg flex items-center justify-center"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </div>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>

          <div className="editorial-card rounded-2xl p-4 text-xs text-[var(--text-muted)] text-center space-y-2">
            <p>
              Format Excel:{" "}
              <span className="font-mono-ipa text-[var(--text-secondary)]">
                word | ipa | translation | example | example_translation
              </span>
            </p>
            <button
              type="button"
              onClick={() => {
                const ws = XLSX.utils.aoa_to_sheet([
                  ["word", "ipa", "translation", "example", "example_translation"],
                  ["apple", "/ˈæp.əl/", "quả táo", "I eat an apple.", "Tôi ăn một quả táo."],
                  ["book", "/bʊk/", "quyển sách", "She reads a book.", "Cô ấy đọc sách."],
                ]);
                const wb = XLSX.utils.book_new();
                XLSX.utils.book_append_sheet(wb, ws, "Vocabulary");
                XLSX.writeFile(wb, "vocabulary_template.xlsx");
              }}
              className="inline-flex items-center gap-1.5 text-[var(--accent-primary)] hover:underline font-bold"
            >
              <Download className="w-3.5 h-3.5" />
              <span>Tải file mẫu Excel</span>
            </button>
          </div>
        </div>

        {/* Right: Words */}
        <div className="flex-1">
          {!selectedTopic ? (
            <div className="editorial-card rounded-2xl h-64 flex flex-col items-center justify-center text-[var(--text-muted)] gap-2">
              <FolderOpen className="w-8 h-8 opacity-50" />
              <p className="text-sm font-medium">Chọn một chủ đề bên trái để quản lý từ vựng</p>
            </div>
          ) : (
            <div className="editorial-card rounded-2xl overflow-hidden">
              <div className="p-5 border-b border-[var(--border-color)] flex items-center justify-between gap-3 flex-wrap">
                <div>
                  <h2 className="font-bold text-lg text-[var(--text-primary)]">
                    {selectedTopic.name}
                  </h2>
                  <p className="font-mono-ipa text-xs text-[var(--text-muted)]">
                    {words.length} từ vựng
                  </p>
                </div>
                <div className="flex gap-2">
                  <input
                    ref={fileRef}
                    type="file"
                    accept=".xlsx,.xls,.csv"
                    className="hidden"
                    onChange={handleFileChange}
                  />
                  <button
                    type="button"
                    onClick={() => fileRef.current.click()}
                    className="px-3.5 py-2 bg-[var(--status-success-bg)] text-[var(--status-success)] text-xs font-bold rounded-xl inline-flex items-center gap-1.5"
                  >
                    <Upload className="w-3.5 h-3.5" />
                    <span>Import Excel</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setShowVocabForm(!showVocabForm);
                      setEditingVocab(null);
                    }}
                    className="px-3.5 py-2 bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-xs font-bold rounded-xl inline-flex items-center gap-1.5"
                  >
                    <Plus className="w-3.5 h-3.5" />
                    <span>Thêm từ</span>
                  </button>
                </div>
              </div>

              {showVocabForm && !editingVocab && (
                <div className="p-4 border-b border-[var(--border-color)]">
                  <VocabForm
                    topicId={selectedTopic.id}
                    onSave={handleVocabSaved}
                    onCancel={() => setShowVocabForm(false)}
                  />
                </div>
              )}

              <div className="p-4">
                {words.length === 0 ? (
                  <div className="text-center text-[var(--text-muted)] py-16 space-y-2">
                    <BookOpen className="w-8 h-8 mx-auto opacity-40" />
                    <p className="text-sm">Chưa có từ vựng nào. Thêm từ mới hoặc Import Excel.</p>
                  </div>
                ) : (
                  <div className="space-y-2">
                    {words.map((vocab, index) => (
                      <div key={vocab.id}>
                        {editingVocab?.id === vocab.id ? (
                          <VocabForm
                            topicId={selectedTopic.id}
                            initial={vocab}
                            onSave={handleVocabSaved}
                            onCancel={() => setEditingVocab(null)}
                          />
                        ) : (
                          <div className="flex items-start gap-3 p-3 rounded-xl hover:bg-[var(--surface-bg-muted)] group border border-transparent hover:border-[var(--border-color)] transition-colors">
                            <span className="font-mono-ipa text-xs text-[var(--text-muted)] mt-1 w-6 text-right">
                              {index + 1}
                            </span>
                            <div className="flex-1 min-w-0">
                              <div className="flex items-center gap-2 flex-wrap">
                                <span className="font-bold text-[var(--text-primary)]">
                                  {vocab.word}
                                </span>
                                {vocab.ipa && (
                                  <span className="font-mono-ipa text-xs text-[var(--status-warning)]">
                                    {vocab.ipa}
                                  </span>
                                )}
                              </div>
                              <p className="text-sm text-[var(--accent-primary)] font-medium">
                                {vocab.translation}
                              </p>
                              {vocab.example && (
                                <p className="text-xs text-[var(--text-secondary)] italic mt-0.5">
                                  "{vocab.example}"
                                </p>
                              )}
                            </div>
                            <div className="flex gap-1.5 opacity-0 group-hover:opacity-100 transition-opacity shrink-0">
                              <button
                                type="button"
                                onClick={() => {
                                  setEditingVocab(vocab);
                                  setShowVocabForm(false);
                                }}
                                className="px-2.5 py-1 text-xs font-semibold text-[var(--accent-primary)] bg-[var(--accent-soft)] rounded-lg"
                              >
                                Sửa
                              </button>
                              <button
                                type="button"
                                onClick={() => handleDeleteVocab(vocab)}
                                className="px-2.5 py-1 text-xs font-semibold text-[var(--status-danger)] bg-[var(--status-danger-bg)] rounded-lg"
                              >
                                Xóa
                              </button>
                            </div>
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
