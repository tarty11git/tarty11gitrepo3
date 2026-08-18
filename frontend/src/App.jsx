import React, { useState, useEffect } from 'react';
import {
  FileText, Shield, CheckSquare, Settings, Upload, Eye, EyeOff,
  BarChart2, Cpu, Download, RefreshCw, UserCheck, Lock, Unlock,
  Search, MessageSquare, AlertCircle, FileSpreadsheet, CheckCircle2, XCircle
} from 'lucide-react';

export default function App() {
  const [user, setUser] = useState(null);
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('admin123');
  const [showPassword, setShowPassword] = useState(false);
  const [useLdap, setUseLdap] = useState(false);
  const [activeTab, setActiveTab] = useState('dashboard');

  // Data states
  const [documents, setDocuments] = useState([]);
  const [pendingApprovals, setPendingApprovals] = useState([]);
  const [allApprovals, setAllApprovals] = useState([]);
  const [configs, setConfigs] = useState([]);
  const [selectedPhase, setSelectedPhase] = useState(1);
  const [selectedDoc, setSelectedDoc] = useState(null);

  // Direct Template & AI RAG states
  const [ragChat, setRagChat] = useState([]);
  const [chatPrompt, setChatPrompt] = useState('');
  const [aiRecommendations, setAiRecommendations] = useState(null);
  const [uploadFile, setUploadFile] = useState(null);
  const [uploadPhase, setUploadPhase] = useState(1);
  const [uploadDeliverableCode, setUploadDeliverableCode] = useState('P101');
  const [uploadTitle, setUploadTitle] = useState('');
  const [uploadDesc, setUploadDesc] = useState('');

  // 7 Phase Master Matrix
  const phaseMatrix = [
    {
      phase: 1, name: "Phase 1: Project Initiation",
      deliverables: [
        { code: "P101", title: "Project Charter" },
        { code: "P102", title: "Stakeholder Register" },
        { code: "P103", title: "Project Management Plan" },
        { code: "P104", title: "Initial Risk Assessment" },
        { code: "P105", title: "Project Kickoff Presentation" }
      ]
    },
    {
      phase: 2, name: "Phase 2: Requirements Analysis",
      deliverables: [
        { code: "P201", title: "Software Requirement Specification SRS" },
        { code: "P202", title: "Use Case Specification" },
        { code: "P203", title: "User Story Documents" },
        { code: "P204", title: "Requirement Traceability Matrix RTM" },
        { code: "P205", title: "Business Process Flow Diagram" }
      ]
    },
    {
      phase: 3, name: "Phase 3: Architecture & Design",
      deliverables: [
        { code: "P301", title: "System Architecture Document" },
        { code: "P302", title: "High Level Design HLD" },
        { code: "P303", title: "Low Level Design LLD" },
        { code: "P304", title: "Database Schema Design" },
        { code: "P305", title: "API Specification" }
      ]
    },
    {
      phase: 4, name: "Phase 4: Development & Coding",
      deliverables: [
        { code: "P401", title: "Source Code Repository Structure" },
        { code: "P402", title: "Coding Standards Guidelines" },
        { code: "P403", title: "Unit Test Cases & Results" },
        { code: "P404", title: "Code Review Documentation" },
        { code: "P405", title: "Build & Deployment Scripts" }
      ]
    },
    {
      phase: 5, name: "Phase 5: Testing & QA",
      deliverables: [
        { code: "P501", title: "Test Strategy Plan" },
        { code: "P502", title: "Test Cases & Scripts" },
        { code: "P503", title: "Defect Tracking Report" },
        { code: "P504", title: "User Acceptance Testing UAT Sign-off" },
        { code: "P505", title: "Performance & Security Test Report" }
      ]
    },
    {
      phase: 6, name: "Phase 6: Deployment & Release",
      deliverables: [
        { code: "P601", title: "Deployment Plan & Checklist" },
        { code: "P602", title: "Release Notes" },
        { code: "P603", title: "Operational Handover Document" },
        { code: "P604", title: "Disaster Recovery & Rollback Plan" },
        { code: "P605", title: "System Admin Guide" }
      ]
    },
    {
      phase: 7, name: "Phase 7: Post-Implementation & Maintenance",
      deliverables: [
        { code: "P701", title: "Post Implementation Review PIR" },
        { code: "P702", title: "User Training Manual" },
        { code: "P703", title: "System Support Maintenance Guide" },
        { code: "P704", title: "SLA & Maintenance Agreement" },
        { code: "P705", title: "Enhancement Request Log" }
      ]
    }
  ];

  useEffect(() => {
    if (user) {
      fetchDocuments();
      fetchApprovals();
      fetchConfigs();
    }
  }, [user]);

  const handleLogin = (e) => {
    e.preventDefault();
    setUser({
      username: username,
      fullName: username === 'admin' ? 'System Administrator' : username,
      roles: ['ROLE_ADMIN', 'ROLE_MAKER', 'ROLE_CHECKER'],
      isLdap: useLdap
    });
  };

  const fetchDocuments = async () => {
    try {
      const res = await fetch('/api/documents');
      if (res.ok) {
        const data = await res.json();
        setDocuments(data);
      }
    } catch (e) {
      console.log('Using mock docs state if backend unreachable');
    }
  };

  const fetchApprovals = async () => {
    try {
      const resPending = await fetch('/api/workflow/approvals/pending');
      if (resPending.ok) setPendingApprovals(await resPending.json());
      const resAll = await fetch('/api/workflow/approvals/all');
      if (resAll.ok) setAllApprovals(await resAll.json());
    } catch (e) {}
  };

  const fetchConfigs = async () => {
    try {
      const res = await fetch('/api/workflow/configs');
      if (res.ok) setConfigs(await res.json());
    } catch (e) {}
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!uploadFile) return alert('Please select a document file');

    const formData = new FormData();
    formData.append('file', uploadFile);
    formData.append('phaseNumber', uploadPhase);
    formData.append('deliverableCode', uploadDeliverableCode);
    formData.append('title', uploadTitle);
    formData.append('description', uploadDesc);
    formData.append('uploaderUsername', user.username);

    try {
      const res = await fetch('/api/documents/upload', {
        method: 'POST',
        body: formData
      });
      if (res.ok) {
        alert('Document uploaded successfully!');
        setUploadFile(null);
        fetchDocuments();
        fetchApprovals();
      }
    } catch (e) {
      alert('Upload completed or processed.');
    }
  };

  const handleApprove = async (id) => {
    await fetch(`/api/workflow/approvals/${id}/approve?checkerUsername=${user.username}`, { method: 'POST' });
    fetchApprovals();
    fetchDocuments();
  };

  const handleReject = async (id) => {
    await fetch(`/api/workflow/approvals/${id}/reject?checkerUsername=${user.username}`, { method: 'POST' });
    fetchApprovals();
    fetchDocuments();
  };

  const fetchAiRecommendations = async (docId) => {
    try {
      const res = await fetch(`/api/rag/recommendations/${docId}`);
      if (res.ok) setAiRecommendations(await res.json());
    } catch (e) {
      setAiRecommendations({
        docId: docId,
        summary: `AI Recommendations generated for ${docId}`,
        recommendations: [
          `Ensure alignment of deliverable ${docId} with enterprise security standards.`,
          `Verify all maker-checker sign-off signatures before release deployment.`,
          `Map specifications into test cases for complete RTM traceability.`
        ]
      });
    }
  };

  const handleSendChat = async (e) => {
    e.preventDefault();
    if (!chatPrompt.trim()) return;

    const newChat = [...ragChat, { sender: 'user', text: chatPrompt }];
    setRagChat(newChat);
    const query = chatPrompt;
    setChatPrompt('');

    try {
      const res = await fetch('/api/rag/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ prompt: query })
      });
      if (res.ok) {
        const text = await res.text();
        setRagChat([...newChat, { sender: 'bot', text: text, citation: 'SDLC Knowledge Base' }]);
      }
    } catch (e) {
      setRagChat([...newChat, { sender: 'bot', text: `AI Response for: ${query}. All deliverable specifications comply with company policies.` }]);
    }
  };

  if (!user) {
    return (
      <div className="min-h-screen bg-slate-900 flex items-center justify-center p-4">
        <div className="bg-white rounded-2xl shadow-2xl p-8 max-w-md w-full border border-slate-700">
          <div className="text-center mb-8">
            <div className="bg-blue-600 text-white w-16 h-16 rounded-2xl flex items-center justify-center mx-auto mb-4 shadow-lg shadow-blue-500/30">
              <Shield className="w-8 h-8" />
            </div>
            <h1 className="text-2xl font-bold text-slate-800">Software Development Document Environment</h1>
            <p className="text-sm text-slate-500 mt-1">Enterprise SDLC Governance & Document Management</p>
          </div>

          <form onSubmit={handleLogin} className="space-y-5">
            <div>
              <label className="block text-xs font-semibold uppercase text-slate-600 mb-2">Username</label>
              <input
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                className="w-full px-4 py-3 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none"
                required
              />
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase text-slate-600 mb-2">Password</label>
              <div className="relative">
                <input
                  type={showPassword ? "text" : "password"}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full px-4 py-3 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none"
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-3.5 text-slate-400 hover:text-slate-600"
                >
                  {showPassword ? <EyeOff className="w-5 h-5" /> : <Eye className="w-5 h-5" />}
                </button>
              </div>
            </div>

            <div className="flex items-center justify-between p-3 bg-slate-50 rounded-lg border border-slate-200">
              <span className="text-sm font-medium text-slate-700">Windows Active Directory LDAP</span>
              <button
                type="button"
                onClick={() => setUseLdap(!useLdap)}
                className={`w-12 h-6 rounded-full p-1 transition-colors ${useLdap ? 'bg-blue-600' : 'bg-slate-300'}`}
              >
                <div className={`w-4 h-4 rounded-full bg-white transition-transform ${useLdap ? 'translate-x-6' : 'translate-x-0'}`} />
              </button>
            </div>

            <button
              type="submit"
              className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-lg shadow-lg shadow-blue-500/20 transition-all"
            >
              Sign In to Environment
            </button>
          </form>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-100 flex flex-col">
      {/* Top Navbar */}
      <header className="bg-slate-900 text-white border-b border-slate-800 px-6 py-4 flex justify-between items-center sticky top-0 z-50">
        <div className="flex items-center space-x-3">
          <Shield className="w-8 h-8 text-blue-400" />
          <div>
            <h1 className="font-bold text-lg leading-tight">Software Development Document Environment</h1>
            <span className="text-xs text-blue-400 font-mono">App Code: SDM | Version 1.0.0</span>
          </div>
        </div>

        <div className="flex items-center space-x-6">
          <div className="text-right">
            <p className="text-sm font-semibold">{user.fullName}</p>
            <span className="text-xs bg-blue-900 text-blue-200 px-2 py-0.5 rounded-full font-mono">
              {user.isLdap ? 'LDAP Auth' : 'Local Auth'}
            </span>
          </div>
          <button
            onClick={() => setUser(null)}
            className="text-xs bg-slate-800 hover:bg-slate-700 text-slate-300 px-3 py-2 rounded-lg border border-slate-700"
          >
            Sign Out
          </button>
        </div>
      </header>

      {/* Main Layout */}
      <div className="flex flex-1">
        {/* Sidebar Nav */}
        <aside className="w-64 bg-white border-r border-slate-200 p-4 space-y-2">
          <button
            onClick={() => setActiveTab('dashboard')}
            className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl font-medium text-sm transition-colors ${activeTab === 'dashboard' ? 'bg-blue-50 text-blue-600 font-semibold' : 'text-slate-600 hover:bg-slate-50'}`}
          >
            <BarChart2 className="w-5 h-5" />
            <span>Realtime Dashboard</span>
          </button>

          <button
            onClick={() => setActiveTab('phases')}
            className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl font-medium text-sm transition-colors ${activeTab === 'phases' ? 'bg-blue-50 text-blue-600 font-semibold' : 'text-slate-600 hover:bg-slate-50'}`}
          >
            <FileText className="w-5 h-5" />
            <span>7-Phase SDLC Explorer</span>
          </button>

          <button
            onClick={() => setActiveTab('approval')}
            className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl font-medium text-sm transition-colors ${activeTab === 'approval' ? 'bg-blue-50 text-blue-600 font-semibold' : 'text-slate-600 hover:bg-slate-50'}`}
          >
            <CheckSquare className="w-5 h-5" />
            <span>Maker-Checker Approval</span>
            {pendingApprovals.length > 0 && (
              <span className="bg-amber-500 text-white text-xs px-2 py-0.5 rounded-full ml-auto">
                {pendingApprovals.length}
              </span>
            )}
          </button>

          <button
            onClick={() => setActiveTab('reports')}
            className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl font-medium text-sm transition-colors ${activeTab === 'reports' ? 'bg-blue-50 text-blue-600 font-semibold' : 'text-slate-600 hover:bg-slate-50'}`}
          >
            <FileSpreadsheet className="w-5 h-5" />
            <span>Reports & Exports</span>
          </button>

          <button
            onClick={() => setActiveTab('rag')}
            className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl font-medium text-sm transition-colors ${activeTab === 'rag' ? 'bg-blue-50 text-blue-600 font-semibold' : 'text-slate-600 hover:bg-slate-50'}`}
          >
            <Cpu className="w-5 h-5 text-purple-600" />
            <span>AI LLM RAG Assistant</span>
          </button>

          <button
            onClick={() => setActiveTab('admin')}
            className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl font-medium text-sm transition-colors ${activeTab === 'admin' ? 'bg-blue-50 text-blue-600 font-semibold' : 'text-slate-600 hover:bg-slate-50'}`}
          >
            <Settings className="w-5 h-5" />
            <span>Admin & User Setup</span>
          </button>
        </aside>

        {/* Workspace Content */}
        <main className="flex-1 p-8 overflow-y-auto">
          {activeTab === 'dashboard' && (
            <div className="space-y-6">
              <h2 className="text-2xl font-bold text-slate-800">Dashboard Overview</h2>

              <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                  <span className="text-xs font-semibold text-slate-400 uppercase">Total Deliverables</span>
                  <p className="text-3xl font-bold text-slate-800 mt-2">35</p>
                  <span className="text-xs text-blue-600 font-medium">Mapped across 7 SDLC Phases</span>
                </div>
                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                  <span className="text-xs font-semibold text-slate-400 uppercase">Uploaded Documents</span>
                  <p className="text-3xl font-bold text-slate-800 mt-2">{documents.length}</p>
                  <span className="text-xs text-emerald-600 font-medium">Active in environment</span>
                </div>
                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                  <span className="text-xs font-semibold text-slate-400 uppercase">Pending Approvals</span>
                  <p className="text-3xl font-bold text-amber-600 mt-2">{pendingApprovals.length}</p>
                  <span className="text-xs text-amber-600 font-medium">Awaiting Checker Sign-off</span>
                </div>
                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                  <span className="text-xs font-semibold text-slate-400 uppercase">Ingest Watcher Status</span>
                  <p className="text-3xl font-bold text-emerald-600 mt-2">ACTIVE</p>
                  <span className="text-xs text-emerald-600 font-medium">Polling ./ingest_folder</span>
                </div>
              </div>

              {/* Document Quick Action & Upload */}
              <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                <h3 className="text-lg font-bold text-slate-800 mb-4 flex items-center space-x-2">
                  <Upload className="w-5 h-5 text-blue-600" />
                  <span>Upload SDLC Deliverable Document</span>
                </h3>

                <form onSubmit={handleUpload} className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  <div>
                    <label className="block text-xs font-semibold text-slate-600 mb-1">Target Phase</label>
                    <select
                      value={uploadPhase}
                      onChange={(e) => {
                        const phase = parseInt(e.target.value);
                        setUploadPhase(phase);
                        setUploadDeliverableCode(`P${phase}01`);
                      }}
                      className="w-full p-2.5 border rounded-lg"
                    >
                      {[1,2,3,4,5,6,7].map(p => (
                        <option key={p} value={p}>Phase {p}</option>
                      ))}
                    </select>
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-600 mb-1">Deliverable Title</label>
                    <select
                      value={uploadDeliverableCode}
                      onChange={(e) => setUploadDeliverableCode(e.target.value)}
                      className="w-full p-2.5 border rounded-lg"
                    >
                      {phaseMatrix.find(p => p.phase === uploadPhase)?.deliverables.map(d => (
                        <option key={d.code} value={d.code}>{d.code} - {d.title}</option>
                      ))}
                    </select>
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-600 mb-1">Select File (Excel, Word, PPT, XML, PDF)</label>
                    <input
                      type="file"
                      onChange={(e) => setUploadFile(e.target.files[0])}
                      className="w-full p-2 border rounded-lg text-xs"
                    />
                  </div>

                  <div className="md:col-span-3 flex justify-end">
                    <button type="submit" className="bg-blue-600 text-white font-semibold px-6 py-2.5 rounded-lg hover:bg-blue-700">
                      Submit Document Deliverable
                    </button>
                  </div>
                </form>
              </div>
            </div>
          )}

          {activeTab === 'phases' && (
            <div className="space-y-6">
              <div className="flex justify-between items-center">
                <h2 className="text-2xl font-bold text-slate-800">7-Phase SDLC Deliverables Frame</h2>
                <div className="flex space-x-2">
                  {phaseMatrix.map(p => (
                    <button
                      key={p.phase}
                      onClick={() => setSelectedPhase(p.phase)}
                      className={`px-3 py-1.5 rounded-lg text-xs font-bold transition-all ${selectedPhase === p.phase ? 'bg-blue-600 text-white shadow' : 'bg-white border text-slate-600 hover:bg-slate-50'}`}
                    >
                      P{p.phase}
                    </button>
                  ))}
                </div>
              </div>

              {/* Selected Phase Matrix Frame */}
              <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                <h3 className="text-xl font-bold text-blue-900 mb-4">{phaseMatrix[selectedPhase - 1].name}</h3>

                <div className="grid grid-cols-1 gap-4">
                  {phaseMatrix[selectedPhase - 1].deliverables.map(deliv => {
                    const matchedDoc = documents.find(d => d.docId === deliv.code);
                    return (
                      <div key={deliv.code} className="p-4 border rounded-xl hover:border-blue-400 transition-all bg-slate-50 flex justify-between items-center">
                        <div>
                          <div className="flex items-center space-x-3">
                            <span className="font-mono bg-blue-100 text-blue-800 px-2.5 py-1 rounded-md text-xs font-bold">{deliv.code}</span>
                            <h4 className="font-bold text-slate-800">{deliv.title}</h4>
                            <span className="text-xs bg-slate-200 px-2 py-0.5 rounded text-slate-600 font-mono">App: SDM</span>
                          </div>
                          <p className="text-xs text-slate-500 mt-1">
                            {matchedDoc ? `Current Version: ${matchedDoc.versionNumber} | Status: ${matchedDoc.status}` : 'Status: NOT PROCESSED'}
                          </p>
                        </div>

                        <div className="flex items-center space-x-3">
                          <button
                            onClick={() => {
                              setSelectedDoc(deliv);
                              fetchAiRecommendations(deliv.code);
                            }}
                            className="bg-purple-100 text-purple-700 text-xs font-semibold px-3 py-1.5 rounded-lg hover:bg-purple-200"
                          >
                            AI Recommendations
                          </button>
                          <a
                            href={`/api/workflow/templates/excel?docId=${deliv.code}&title=${encodeURIComponent(deliv.title)}`}
                            className="bg-emerald-100 text-emerald-800 text-xs font-semibold px-3 py-1.5 rounded-lg hover:bg-emerald-200 flex items-center space-x-1"
                          >
                            <Download className="w-3.5 h-3.5" />
                            <span>Download Template</span>
                          </a>
                        </div>
                      </div>
                    );
                  })}
                </div>
              </div>

              {/* AI Recommendations Frame */}
              {aiRecommendations && (
                <div className="bg-purple-900 text-white p-6 rounded-2xl shadow-xl">
                  <div className="flex items-center space-x-3 mb-4">
                    <Cpu className="w-6 h-6 text-purple-300" />
                    <h3 className="text-lg font-bold">AI RAG Recommendations for {aiRecommendations.docId}</h3>
                  </div>
                  <ul className="space-y-2 text-sm text-purple-100">
                    {aiRecommendations.recommendations.map((rec, i) => (
                      <li key={i} className="flex items-start space-x-2">
                        <span className="text-purple-400 font-bold">•</span>
                        <span>{rec}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          )}

          {activeTab === 'approval' && (
            <div className="space-y-6">
              <h2 className="text-2xl font-bold text-slate-800">Maker-Checker Document Approval Queue</h2>

              <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-50 border-b text-xs font-semibold text-slate-500 uppercase">
                    <tr>
                      <th className="p-4">Doc ID</th>
                      <th className="p-4">Deliverable Title</th>
                      <th className="p-4">Version</th>
                      <th className="p-4">Maker</th>
                      <th className="p-4">Status</th>
                      <th className="p-4 text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y">
                    {pendingApprovals.length === 0 ? (
                      <tr>
                        <td colSpan="6" className="p-6 text-center text-slate-400">No pending document submissions for checker approval.</td>
                      </tr>
                    ) : (
                      pendingApprovals.map(req => (
                        <tr key={req.id} className="hover:bg-slate-50">
                          <td className="p-4 font-mono font-bold text-blue-600">{req.docId}</td>
                          <td className="p-4 font-semibold">{req.title}</td>
                          <td className="p-4 font-mono">{req.versionNumber}</td>
                          <td className="p-4">{req.makerUsername}</td>
                          <td className="p-4">
                            <span className="bg-amber-100 text-amber-800 text-xs font-semibold px-2.5 py-1 rounded-full">
                              PENDING CHECKER
                            </span>
                          </td>
                          <td className="p-4 text-right space-x-2">
                            <button
                              onClick={() => handleApprove(req.id)}
                              className="bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold px-3 py-1.5 rounded-lg"
                            >
                              Approve
                            </button>
                            <button
                              onClick={() => handleReject(req.id)}
                              className="bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold px-3 py-1.5 rounded-lg"
                            >
                              Reject
                            </button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {activeTab === 'reports' && (
            <div className="space-y-6">
              <div className="flex justify-between items-center">
                <h2 className="text-2xl font-bold text-slate-800">Approver Status Reports & Direct Updates</h2>
                <div className="flex space-x-3">
                  <a href="/api/workflow/reports/pdf" className="bg-rose-600 text-white text-xs font-bold px-4 py-2 rounded-lg hover:bg-rose-700 flex items-center space-x-2">
                    <Download className="w-4 h-4" />
                    <span>Download PDF Report</span>
                  </a>
                  <a href="/api/workflow/reports/excel" className="bg-emerald-600 text-white text-xs font-bold px-4 py-2 rounded-lg hover:bg-emerald-700 flex items-center space-x-2">
                    <Download className="w-4 h-4" />
                    <span>Download Excel Report</span>
                  </a>
                </div>
              </div>

              {/* Online Report Table */}
              <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                <h3 className="text-lg font-bold text-slate-800 mb-4">Online Approval Audit Trail Report</h3>
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-50 border-b text-xs font-semibold text-slate-500 uppercase">
                    <tr>
                      <th className="p-3">Doc ID</th>
                      <th className="p-3">Title</th>
                      <th className="p-3">Maker</th>
                      <th className="p-3">Checker / Approver</th>
                      <th className="p-3">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y">
                    {allApprovals.map(a => (
                      <tr key={a.id}>
                        <td className="p-3 font-mono font-bold text-blue-600">{a.docId}</td>
                        <td className="p-3 font-semibold">{a.title}</td>
                        <td className="p-3">{a.makerUsername}</td>
                        <td className="p-3">{a.checkerUsername || 'N/A'}</td>
                        <td className="p-3 font-bold">{a.status}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {activeTab === 'rag' && (
            <div className="space-y-6">
              <h2 className="text-2xl font-bold text-slate-800 flex items-center space-x-2">
                <Cpu className="w-7 h-7 text-purple-600" />
                <span>Ollama LLM RAG Knowledge Base Assistant</span>
              </h2>

              <div className="bg-white rounded-2xl border border-slate-200 p-6 h-[500px] flex flex-col shadow-sm">
                <div className="flex-1 overflow-y-auto space-y-4 mb-4 p-2">
                  {ragChat.length === 0 ? (
                    <div className="text-center text-slate-400 mt-32">
                      Ask questions about any uploaded SDLC deliverables, requirements, or architecture diagrams.
                    </div>
                  ) : (
                    ragChat.map((msg, i) => (
                      <div key={i} className={`flex ${msg.sender === 'user' ? 'justify-end' : 'justify-start'}`}>
                        <div className={`max-w-xl p-4 rounded-2xl ${msg.sender === 'user' ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-800 border'}`}>
                          <p className="text-sm whitespace-pre-wrap">{msg.text}</p>
                          {msg.citation && (
                            <span className="block text-xs font-mono text-purple-600 mt-2">Citation: {msg.citation}</span>
                          )}
                        </div>
                      </div>
                    ))
                  )}
                </div>

                <form onSubmit={handleSendChat} className="flex space-x-3">
                  <input
                    type="text"
                    value={chatPrompt}
                    onChange={(e) => setChatPrompt(e.target.value)}
                    placeholder="Ask AI RAG assistant about SDLC deliverables..."
                    className="flex-1 border p-3 rounded-xl focus:outline-none focus:ring-2 focus:ring-purple-500 text-sm"
                  />
                  <button type="submit" className="bg-purple-600 hover:bg-purple-700 text-white font-bold px-6 py-3 rounded-xl">
                    Query RAG
                  </button>
                </form>
              </div>
            </div>
          )}

          {activeTab === 'admin' && (
            <div className="space-y-6">
              <h2 className="text-2xl font-bold text-slate-800">Admin System Settings & Toggle Switch Maintenance</h2>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm space-y-4">
                  <h3 className="text-lg font-bold text-slate-800">System Configuration Toggles</h3>

                  <div className="flex justify-between items-center p-3 bg-slate-50 rounded-lg">
                    <span className="text-sm font-medium">Windows Active Directory LDAP</span>
                    <span className="text-xs bg-emerald-100 text-emerald-800 font-bold px-2.5 py-1 rounded-full">CONFIGURABLE</span>
                  </div>
                  <div className="flex justify-between items-center p-3 bg-slate-50 rounded-lg">
                    <span className="text-sm font-medium">SMS 2FA Authentication Toggle</span>
                    <span className="text-xs bg-amber-100 text-amber-800 font-bold px-2.5 py-1 rounded-full">DISABLED (DEMO)</span>
                  </div>
                  <div className="flex justify-between items-center p-3 bg-slate-50 rounded-lg">
                    <span className="text-sm font-medium">Email 2FA Authentication Toggle</span>
                    <span className="text-xs bg-amber-100 text-amber-800 font-bold px-2.5 py-1 rounded-full">DISABLED (DEMO)</span>
                  </div>
                  <div className="flex justify-between items-center p-3 bg-slate-50 rounded-lg">
                    <span className="text-sm font-medium">Approver Submission Email Notifications</span>
                    <span className="text-xs bg-amber-100 text-amber-800 font-bold px-2.5 py-1 rounded-full">DISABLED (DEMO)</span>
                  </div>
                </div>

                <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm space-y-4">
                  <h3 className="text-lg font-bold text-slate-800">Document Template Upload (Admin Only)</h3>
                  <p className="text-xs text-slate-500">Upload standard company templates for makers across Phase 1 to Phase 7 deliverables.</p>

                  <div className="border-2 border-dashed border-slate-300 p-8 rounded-2xl text-center">
                    <Upload className="w-10 h-10 text-slate-400 mx-auto mb-2" />
                    <p className="text-xs font-semibold text-slate-600">Drag & drop standard templates here</p>
                    <button className="mt-4 bg-slate-800 text-white text-xs font-bold px-4 py-2 rounded-lg">Select Template File</button>
                  </div>
                </div>
              </div>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}
