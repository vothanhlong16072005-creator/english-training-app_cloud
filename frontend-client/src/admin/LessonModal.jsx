import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../auth/apiClient";
import { getUser, logout } from "../auth/authUtils";
import Sidebar from "../Layout/Sidebar";
import LessonEditor from "../admin/LessonEditor";
import { Trash2, Search, Calendar, Eye, Pencil, Video } from "lucide-react";

function ConfirmModal({ lesson, onClose, onConfirm, loading }) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
      <div className="w-full max-w-sm editorial-card rounded-2xl shadow-2xl p-6 text-center">
        <div className="w-12 h-12 bg-[var(--status-danger-bg)] text-[var(--status-danger)] rounded-xl flex items-center justify-center mx-auto mb-4">
          <Trash2 className="w-6 h-6" />
        </div>
        <h3 className="text-lg font-bold text-[var(--text-primary)] mb-1.5">Xóa bài học?</h3>
        <p className="text-sm text-[var(--text-secondary)] mb-6">
          Bài học <span className="font-semibold text-[var(--text-primary)]">"{lesson.title}"</span>{" "}
          sẽ bị xóa vĩnh viễn.
        </p>
        <div className="flex gap-3">
          <button
            type="button"
            onClick={onClose}
            className="flex-1 py-2.5 border border-[var(--border-strong)] text-[var(--text-secondary)] text-sm font-semibold rounded-xl hover:bg-[var(--surface-bg-muted)]"
          >
            Hủy
          </button>
          <button
            type="button"
            onClick={onConfirm}
            disabled={loading}
            className="flex-1 py-2.5 bg-[var(--status-danger)] text-white text-sm font-bold rounded-xl hover:opacity-90 disabled:opacity-60"
          >
            {loading ? "Đang xóa..." : "Xóa bài học"}
          </button>
        </div>
      </div>
    </div>
  );
}

export default function AdminLessons() {
  const navigate = useNavigate();
  const user = getUser();

  const [lessons, setLessons] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");
  const [modalLesson, setModalLesson] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleteLoading, setDeleteLoading] = useState(false);

  useEffect(() => {
    if (!user || user.role !== "ADMIN") {
      navigate("/");
    }
  }, [user, navigate]);

  const fetchLessons = async () => {
    setLoading(true);
    try {
      const res = await api.get("/api/lessons");
      const data = await res.json();
      setLessons(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLessons();
  }, []);

  const handleDelete = async () => {
    setDeleteLoading(true);
    try {
      await api.delete(`/api/lessons/${deleteTarget.id}`);
      setDeleteTarget(null);
      fetchLessons();
    } catch (err) {
      console.error(err);
    } finally {
      setDeleteLoading(false);
    }
  };

  const filtered = lessons.filter((l) =>
    l.title?.toLowerCase().includes(search.toLowerCase())
  );

  const getYouTubeThumb = (lesson) => {
    const vid = lesson.videoId || lesson.youtubeUrl?.split("v=")[1]?.split("&")[0];
    return vid ? `https://img.youtube.com/vi/${vid}/mqdefault.jpg` : null;
  };

  return (
    <div className="min-h-screen bg-[var(--page-bg)] text-[var(--text-primary)] p-4 lg:p-8 flex flex-col lg:flex-row gap-6">
      <Sidebar
        user={user}
        lessonCount={lessons.length}
        onNavigateHome={() => navigate("/")}
        onLogout={logout}
        onAddLesson={() => setModalLesson({})}
      />

      <main className="flex-1 editorial-card rounded-2xl flex flex-col overflow-hidden">
        {/* Top Bar */}
        <div className="p-6 border-b border-[var(--border-color)] flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div>
            <h1 className="text-2xl font-extrabold text-[var(--text-primary)] tracking-tight">
              Quản Lý Bài Học Video
            </h1>
            <p className="text-sm text-[var(--text-secondary)] mt-0.5">
              Tạo mới, chỉnh sửa phụ đề và quản lý nội dung luyện nói AI
            </p>
          </div>

          <div className="relative w-full md:w-72">
            <Search className="w-4 h-4 text-[var(--text-muted)] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
            <input
              type="text"
              placeholder="Tìm kiếm bài học..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full pl-10 pr-4 py-2.5 bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] rounded-xl text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
            />
          </div>
        </div>

        {/* Grid */}
        <div className="p-6 overflow-y-auto flex-1 bg-[var(--page-bg)]/50">
          <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-5">
            {loading ? (
              [1, 2, 3].map((i) => (
                <div key={i} className="h-72 rounded-2xl skeleton-shimmer" />
              ))
            ) : filtered.length === 0 ? (
              <div className="col-span-full py-20 text-center text-[var(--text-muted)] text-sm">
                {search ? "Không tìm thấy bài học phù hợp." : "Chưa có bài học nào trong hệ thống."}
              </div>
            ) : (
              filtered.map((lesson) => (
                <div
                  key={lesson.id}
                  className="group editorial-card editorial-card-interactive rounded-2xl p-4 flex flex-col"
                >
                  <div className="relative w-full aspect-video mb-4 overflow-hidden rounded-xl bg-[var(--surface-bg-muted)]">
                    {getYouTubeThumb(lesson) ? (
                      <img
                        src={getYouTubeThumb(lesson)}
                        alt={lesson.title}
                        className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
                      />
                    ) : (
                      <div className="flex items-center justify-center w-full h-full text-[var(--text-muted)]">
                        <Video className="w-8 h-8" />
                      </div>
                    )}
                    <div className="font-mono-ipa absolute top-2.5 right-2.5 bg-[var(--surface-bg)]/90 backdrop-blur-sm px-2 py-0.5 rounded-md text-xs font-bold text-[var(--text-primary)] border border-[var(--border-color)]">
                      #{lesson.id}
                    </div>
                  </div>

                  <h3 className="text-base font-bold text-[var(--text-primary)] leading-snug mb-1.5 line-clamp-2">
                    {lesson.title}
                  </h3>

                  <p className="text-xs sm:text-sm text-[var(--text-secondary)] flex-grow line-clamp-2 mb-3">
                    {lesson.description || "Chưa có mô tả bài học."}
                  </p>

                  <div className="font-mono-ipa text-xs text-[var(--text-muted)] mb-4 flex items-center gap-1.5">
                    <Calendar className="w-3.5 h-3.5" />
                    <span>
                      {lesson.createdAt
                        ? new Date(lesson.createdAt).toLocaleDateString("vi-VN")
                        : "—"}
                    </span>
                  </div>

                  <div className="grid grid-cols-3 gap-2 pt-3 border-t border-[var(--border-color)]">
                    <button
                      type="button"
                      onClick={() => navigate(`/lesson/${lesson.id}`)}
                      className="py-2 text-xs font-semibold text-[var(--text-primary)] bg-[var(--surface-bg-muted)] hover:bg-[var(--surface-hover)] rounded-lg inline-flex items-center justify-center gap-1"
                    >
                      <Eye className="w-3.5 h-3.5" />
                      <span>Xem</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => setModalLesson(lesson)}
                      className="py-2 text-xs font-semibold text-[var(--accent-primary)] bg-[var(--accent-soft)] hover:opacity-80 rounded-lg inline-flex items-center justify-center gap-1"
                    >
                      <Pencil className="w-3.5 h-3.5" />
                      <span>Sửa</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => setDeleteTarget(lesson)}
                      className="py-2 text-xs font-semibold text-[var(--status-danger)] bg-[var(--status-danger-bg)] hover:opacity-80 rounded-lg inline-flex items-center justify-center gap-1"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                      <span>Xóa</span>
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </main>

      {modalLesson !== null && (
        <LessonEditor
          initialLesson={modalLesson}
          onClose={() => setModalLesson(null)}
          onSaved={fetchLessons}
        />
      )}

      {deleteTarget && (
        <ConfirmModal
          lesson={deleteTarget}
          onClose={() => setDeleteTarget(null)}
          onConfirm={handleDelete}
          loading={deleteLoading}
        />
      )}
    </div>
  );
}
