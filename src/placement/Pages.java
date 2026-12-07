package placement;

import java.util.List;
import java.util.Locale;
import placement.Models.Application;
import placement.Models.BranchStat;
import placement.Models.Company;
import placement.Models.CompanyStat;
import placement.Models.Interview;
import placement.Models.Placement;
import placement.Models.Student;
import placement.Models.Summary;

/**
 * Builds every HTML page as a String (modern SaaS dashboard design).
 * Pure presentation: no SQL, no sessions, no routing. All user data goes through esc() to prevent XSS.
 * Charts are pure CSS (conic-gradient donut, bars, columns); the small script at the bottom of the
 * layout only adds conveniences (mobile menu, live table filter, date badges) and the app works without it.
 */
public final class Pages {
    private Pages() {}

    // =====================================================================
    //  STYLES
    // =====================================================================

    static final String CSS = """
        :root{--navy:#0b1226;--navy2:#131c36;--primary:#4f46e5;--primary-d:#4338ca;--primary-l:#eef2ff;
        --bg:#f3f5fa;--card:#ffffff;--ink:#0f172a;--ink2:#334155;--muted:#64748b;--line:#e5e9f2;
        --green:#16a34a;--green-l:#dcfce7;--amber:#b45309;--amber-l:#fef3c7;--red:#b91c1c;--red-l:#fee2e2;
        --blue:#2563eb;--blue-l:#dbeafe;--r:14px;
        --shadow:0 1px 2px rgba(15,23,42,.05),0 4px 14px rgba(15,23,42,.05);
        --shadow-h:0 10px 28px rgba(15,23,42,.12)}
        *{box-sizing:border-box}
        html{-webkit-text-size-adjust:100%}
        body{margin:0;font-family:Inter,system-ui,-apple-system,"Segoe UI",Roboto,"Helvetica Neue",Arial,sans-serif;
        background:var(--bg);color:var(--ink);font-size:14px;line-height:1.5;-webkit-font-smoothing:antialiased}
        a{color:var(--primary);text-decoration:none}
        a:hover{color:var(--primary-d)}
        h1,h2,h3,p{margin:0}
        .ic{width:18px;height:18px;flex:none}
        :focus-visible{outline:2px solid #818cf8;outline-offset:2px}

        /* ---------- sidebar ---------- */
        .sidebar{position:fixed;top:0;bottom:0;left:0;width:260px;background:linear-gradient(180deg,var(--navy) 0%,var(--navy2) 100%);
        color:#cbd5e1;display:flex;flex-direction:column;padding:20px 14px;z-index:40;transition:transform .25s ease;overflow-y:auto}
        .brand{display:flex;align-items:center;gap:12px;padding:4px 10px 18px;color:#fff}
        .logo{width:40px;height:40px;border-radius:12px;background:linear-gradient(135deg,#6366f1,#2563eb);display:grid;place-items:center;
        box-shadow:0 8px 18px rgba(79,70,229,.45);color:#fff}
        .brand b{display:block;font-size:16px;line-height:1.2;letter-spacing:-.01em}
        .brand small{color:#8b97b5;font-size:11.5px}
        .nav-label{font-size:10.5px;letter-spacing:.12em;text-transform:uppercase;color:#6b7aa0;padding:16px 12px 6px}
        .nav a{display:flex;align-items:center;gap:12px;padding:10px 12px;border-radius:10px;color:#b4bfd9;font-weight:500;margin-bottom:2px;
        transition:background .15s,color .15s,transform .15s}
        .nav a:hover{background:rgba(255,255,255,.07);color:#fff;transform:translateX(2px)}
        .nav a.on{background:linear-gradient(90deg,rgba(99,102,241,.34),rgba(99,102,241,.08));color:#fff;box-shadow:inset 3px 0 0 #818cf8}
        .side-foot{margin-top:auto;border-top:1px solid rgba(255,255,255,.08);padding-top:14px;display:flex;align-items:center;gap:10px}
        .side-foot .who{flex:1;min-width:0;line-height:1.25}
        .side-foot .who b{display:block;color:#fff;font-size:13px}
        .side-foot .who small{color:#8b97b5;font-size:11.5px}
        .side-foot a.out{display:grid;place-items:center;width:36px;height:36px;border-radius:10px;color:#b4bfd9;background:rgba(255,255,255,.06);transition:.15s}
        .side-foot a.out:hover{background:rgba(239,68,68,.22);color:#fecaca}
        .overlay{display:none}

        /* ---------- shell ---------- */
        .main{margin-left:260px;min-width:0;min-height:100vh}
        .topbar{position:sticky;top:0;z-index:20;background:rgba(243,245,250,.88);backdrop-filter:blur(8px);-webkit-backdrop-filter:blur(8px);
        border-bottom:1px solid var(--line);display:flex;align-items:center;gap:14px;padding:12px 32px}
        .menu-btn{display:none;width:40px;height:40px;border-radius:10px;border:1px solid var(--line);background:#fff;color:var(--ink);cursor:pointer;
        align-items:center;justify-content:center;padding:0}
        .crumbs{color:var(--muted);font-size:13px}
        .crumbs b{color:var(--ink);font-weight:600}
        .top-right{margin-left:auto;display:flex;align-items:center;gap:14px;color:var(--muted);font-size:13px}
        .content{padding:28px 32px 48px;max-width:1280px;margin:0 auto}

        /* ---------- page header ---------- */
        .page-head{display:flex;justify-content:space-between;align-items:flex-end;gap:16px;flex-wrap:wrap;margin-bottom:22px}
        .page-head h1{font-size:26px;letter-spacing:-.02em;line-height:1.2}
        .page-head p{color:var(--muted);margin-top:4px}
        .page-actions{display:flex;gap:10px;flex-wrap:wrap}

        /* ---------- buttons ---------- */
        .btn{display:inline-flex;align-items:center;justify-content:center;gap:8px;font:inherit;font-weight:600;font-size:14px;padding:9px 16px;border-radius:10px;
        border:1px solid var(--line);background:#fff;color:var(--ink2);cursor:pointer;text-decoration:none;box-shadow:0 1px 2px rgba(15,23,42,.05);
        transition:transform .15s,box-shadow .15s,background .15s,border-color .15s;white-space:nowrap}
        .btn:hover{transform:translateY(-1px);box-shadow:0 6px 16px rgba(15,23,42,.10);color:var(--ink)}
        .btn:active{transform:translateY(0)}
        .btn-primary{background:linear-gradient(135deg,#6366f1,#4f46e5);border-color:#4f46e5;color:#fff;box-shadow:0 6px 16px rgba(79,70,229,.30)}
        .btn-primary:hover{background:linear-gradient(135deg,#6d70f5,#4338ca);color:#fff;box-shadow:0 10px 22px rgba(79,70,229,.38)}
        .btn-sm{padding:6px 12px;font-size:13px;border-radius:8px}
        .btn-danger{color:var(--red);background:#fff;border-color:#fecaca}
        .btn-danger:hover{background:var(--red-l);color:var(--red);box-shadow:none}
        .btn-ghost{background:transparent;border-color:transparent;box-shadow:none;color:var(--muted)}
        .btn-ghost:hover{background:#eef0f6;box-shadow:none}

        /* ---------- cards & stats ---------- */
        .card{background:var(--card);border:1px solid var(--line);border-radius:var(--r);box-shadow:var(--shadow);padding:22px;margin-bottom:20px}
        .card h2{font-size:16px;letter-spacing:-.01em}
        .card .sub{color:var(--muted);font-size:13px;margin-top:2px}
        .card-head{display:flex;justify-content:space-between;align-items:flex-start;gap:12px;margin-bottom:18px;flex-wrap:wrap}
        .grid{display:grid;gap:20px}
        .g4{grid-template-columns:repeat(4,minmax(0,1fr))}
        .g2{grid-template-columns:repeat(2,minmax(0,1fr))}
        .g-6-4{grid-template-columns:minmax(0,3fr) minmax(0,2fr)}
        .g-4-6{grid-template-columns:minmax(0,2fr) minmax(0,3fr)}
        .grid > .card{margin-bottom:0}
        .grid + .card, .grid + .grid, .card + .grid{margin-top:20px}
        .stat{background:var(--card);border:1px solid var(--line);border-radius:var(--r);box-shadow:var(--shadow);padding:20px;display:flex;gap:16px;
        align-items:center;transition:transform .2s,box-shadow .2s}
        .stat:hover{transform:translateY(-3px);box-shadow:var(--shadow-h)}
        .stat .bubble{width:48px;height:48px;border-radius:14px;display:grid;place-items:center;flex:none}
        .stat .bubble .ic{width:22px;height:22px}
        .stat .num{font-size:28px;font-weight:700;letter-spacing:-.02em;line-height:1.1}
        .stat .lbl{color:var(--muted);font-size:13px;margin-top:2px}
        .stat .hint{font-size:12px;margin-top:4px;font-weight:600}
        .t-indigo{background:#eef2ff;color:#4f46e5}.t-blue{background:#dbeafe;color:#2563eb}
        .t-green{background:#dcfce7;color:#15803d}.t-amber{background:#fef3c7;color:#b45309}
        .t-rose{background:#ffe4e6;color:#be123c}.t-slate{background:#e2e8f0;color:#334155}
        .good{color:#15803d}.warn{color:#b45309}.mute{color:var(--muted)}

        /* ---------- badges ---------- */
        .badge{display:inline-flex;align-items:center;gap:6px;padding:3px 11px 3px 9px;border-radius:99px;font-size:12px;font-weight:600;white-space:nowrap}
        .badge i{width:7px;height:7px;border-radius:50%;background:currentColor}
        .s-Applied{background:#e0e7ff;color:#3730a3}
        .s-Shortlisted{background:#fef3c7;color:#92400e}
        .s-Rejected{background:#fee2e2;color:#991b1b}
        .s-Selected{background:#dcfce7;color:#166534}
        .pill{display:inline-block;padding:2px 10px;border-radius:8px;font-size:12px;font-weight:600;background:#eef0f6;color:var(--ink2)}
        .pill.hi{background:var(--green-l);color:#166534}.pill.mid{background:var(--blue-l);color:#1d4ed8}.pill.lo{background:var(--amber-l);color:#92400e}
        .pill.pkg{background:var(--primary-l);color:#4338ca}

        /* ---------- tables ---------- */
        .table-card{padding:0;overflow:hidden}
        .toolbar{display:flex;gap:10px;align-items:center;flex-wrap:wrap;padding:16px 18px;border-bottom:1px solid var(--line);margin:0}
        .toolbar .count{margin-left:auto;color:var(--muted);font-size:13px}
        .search{position:relative;flex:1 1 240px;max-width:360px}
        .search .ic{position:absolute;left:12px;top:50%;transform:translateY(-50%);color:#94a3b8;width:16px;height:16px;pointer-events:none}
        .search input{padding-left:36px;width:100%}
        input,select,textarea{font:inherit;font-size:14px;color:var(--ink);padding:9px 12px;border:1px solid #d5dbe8;border-radius:10px;background:#fff;
        transition:border-color .15s,box-shadow .15s;min-width:0}
        input:hover,select:hover{border-color:#b8c1d6}
        input:focus,select:focus{outline:none;border-color:#6366f1;box-shadow:0 0 0 4px rgba(99,102,241,.15)}
        .table-wrap{overflow-x:auto;-webkit-overflow-scrolling:touch}
        table.tbl{width:100%;border-collapse:collapse;font-size:14px}
        .tbl th{text-align:left;padding:12px 18px;background:#f8fafd;color:var(--muted);font-weight:600;font-size:11.5px;text-transform:uppercase;
        letter-spacing:.06em;border-bottom:1px solid var(--line);white-space:nowrap}
        .tbl td{padding:14px 18px;border-bottom:1px solid #eef1f7;vertical-align:middle}
        .tbl tbody tr{transition:background .12s}
        .tbl tbody tr:hover{background:#f8f9ff}
        .tbl tbody tr:last-child td{border-bottom:0}
        .tbl .r{text-align:right}
        .tbl .nowrap{white-space:nowrap}
        .cell-user{display:flex;align-items:center;gap:12px;min-width:200px}
        .cell-user b{display:block;font-weight:600;color:var(--ink)}
        .cell-user small{color:var(--muted);font-size:12.5px}
        .avatar{width:38px;height:38px;border-radius:50%;display:grid;place-items:center;font-weight:700;font-size:13px;flex:none;color:#fff;letter-spacing:.02em}
        .av0{background:linear-gradient(135deg,#6366f1,#4338ca)}.av1{background:linear-gradient(135deg,#0ea5e9,#2563eb)}
        .av2{background:linear-gradient(135deg,#10b981,#047857)}.av3{background:linear-gradient(135deg,#f59e0b,#d97706)}
        .av4{background:linear-gradient(135deg,#ec4899,#be185d)}.av5{background:linear-gradient(135deg,#8b5cf6,#6d28d9)}
        .row-actions{display:flex;gap:8px;justify-content:flex-end;align-items:center}
        form.inline{display:inline-flex;gap:8px;align-items:center;margin:0}
        .empty-state{text-align:center;padding:54px 20px;color:var(--muted)}
        .empty-state .ring{width:64px;height:64px;border-radius:50%;background:var(--primary-l);color:var(--primary);display:grid;place-items:center;margin:0 auto 14px}
        .empty-state .ring .ic{width:28px;height:28px}
        .empty-state b{display:block;color:var(--ink);font-size:16px;margin-bottom:4px}
        .empty-state .btn{margin-top:16px}
        .empty-state[hidden]{display:none}
        .company-logo{width:38px;height:38px;border-radius:10px;display:grid;place-items:center;font-weight:700;color:#fff;flex:none}

        /* ---------- forms ---------- */
        .form-card{max-width:760px}
        .fgrid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:18px 20px}
        .field{display:flex;flex-direction:column;gap:6px}
        .field.full{grid-column:1/-1}
        .field label{font-size:13px;font-weight:600;color:var(--ink2)}
        .field input,.field select{width:100%}
        .field small{color:var(--muted);font-size:12px}
        .form-actions{display:flex;gap:10px;margin-top:24px;padding-top:20px;border-top:1px solid var(--line);align-items:center}
        .inline-form{display:grid;grid-template-columns:1.3fr 1.3fr auto;gap:12px;align-items:end}
        .inline-form.iv{grid-template-columns:1.6fr 1fr 1fr 1.2fr auto}
        .inline-form select,.inline-form input{width:100%}

        /* ---------- flash ---------- */
        .flash{display:flex;align-items:center;gap:10px;padding:12px 14px;border-radius:12px;margin-bottom:20px;font-weight:500;border:1px solid;animation:slide .3s ease}
        .flash span{flex:1}
        .flash button{background:none;border:0;cursor:pointer;color:inherit;opacity:.6;font-size:20px;line-height:1;padding:0 4px}
        .flash button:hover{opacity:1}
        .flash.ok{background:#f0fdf4;color:#166534;border-color:#bbf7d0}
        .flash.err{background:#fef2f2;color:#991b1b;border-color:#fecaca}
        @keyframes slide{from{opacity:0;transform:translateY(-6px)}to{opacity:1;transform:none}}

        /* ---------- charts ---------- */
        .donut-wrap{display:flex;align-items:center;gap:26px;flex-wrap:wrap}
        .donut{--p:0;width:150px;height:150px;border-radius:50%;flex:none;display:grid;place-items:center;
        background:conic-gradient(#4f46e5 calc(var(--p) * 1%),#e8ebf5 0)}
        .donut span{width:106px;height:106px;border-radius:50%;background:#fff;display:grid;place-items:center;align-content:center;text-align:center;
        box-shadow:inset 0 0 0 1px #eef1f7}
        .donut b{font-size:26px;letter-spacing:-.02em;line-height:1.1;display:block}
        .donut em{font-style:normal;color:var(--muted);font-size:11.5px;display:block}
        .legend{display:grid;gap:12px;min-width:150px}
        .legend div{display:flex;align-items:center;gap:10px}
        .legend i{width:12px;height:12px;border-radius:4px;flex:none}
        .legend b{margin-left:auto;padding-left:14px}
        .hbar{margin-bottom:16px}
        .hbar:last-child{margin-bottom:0}
        .hbar-top{display:flex;justify-content:space-between;gap:10px;font-size:13px;margin-bottom:6px}
        .hbar-top span{font-weight:600;color:var(--ink2);overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
        .hbar-top em{font-style:normal;color:var(--muted);white-space:nowrap}
        .track{position:relative;height:10px;border-radius:99px;background:#eceff7;overflow:hidden}
        .track i{position:absolute;left:0;top:0;bottom:0;border-radius:99px;animation:grow .9s cubic-bezier(.2,.8,.2,1)}
        .track .f1{background:#c7d2fe}
        .track .f2{background:linear-gradient(90deg,#6366f1,#4f46e5)}
        .track .fg{background:linear-gradient(90deg,#34d399,#16a34a)}
        @keyframes grow{from{width:0}}
        .chart-legend{display:flex;gap:16px;font-size:12.5px;color:var(--muted);margin-bottom:16px;flex-wrap:wrap}
        .chart-legend span{display:inline-flex;align-items:center;gap:7px}
        .chart-legend i{width:10px;height:10px;border-radius:3px}
        .cols{display:flex;align-items:flex-end;gap:14px;height:200px;padding:8px 4px 0;border-bottom:1px solid var(--line)}
        .col{flex:1;display:flex;flex-direction:column;align-items:center;justify-content:flex-end;height:100%;min-width:0}
        .col .val{font-size:12px;font-weight:700;color:var(--ink2);margin-bottom:6px}
        .col .bar{width:100%;max-width:56px;border-radius:10px 10px 4px 4px;background:linear-gradient(180deg,#818cf8,#4f46e5);min-height:4px;
        transform-origin:bottom;animation:rise .9s cubic-bezier(.2,.8,.2,1)}
        @keyframes rise{from{transform:scaleY(0)}}
        .col-labels{display:flex;gap:14px;padding:8px 4px 0}
        .col-labels span{flex:1;text-align:center;font-size:12.5px;color:var(--muted);font-weight:600;min-width:0;overflow:hidden;text-overflow:ellipsis}
        .meter{display:inline-block;vertical-align:middle;width:110px;height:8px;border-radius:99px;background:#e8ebf5;margin-left:10px;overflow:hidden}
        .meter i{display:block;height:100%;border-radius:99px;background:linear-gradient(90deg,#34d399,#16a34a);animation:grow .9s ease}
        .progress{height:10px;border-radius:99px;background:#e8ebf5;overflow:hidden;margin-top:8px}
        .progress i{display:block;height:100%;border-radius:99px;background:linear-gradient(90deg,#6366f1,#2563eb);animation:grow .9s ease}
        .kv{display:flex;justify-content:space-between;align-items:center;padding:12px 0;border-bottom:1px solid #eef1f7}
        .kv:last-child{border-bottom:0;padding-bottom:0}
        .kv span{color:var(--muted)}

        /* ---------- quick actions / checklist ---------- */
        .actions{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:12px}
        .action{display:flex;align-items:center;gap:12px;padding:14px;border:1px solid var(--line);border-radius:12px;color:var(--ink);font-weight:600;
        background:#fff;transition:transform .15s,box-shadow .15s,border-color .15s}
        .action:hover{transform:translateY(-2px);box-shadow:var(--shadow-h);border-color:#c7d2fe;color:var(--ink)}
        .action .bubble{width:38px;height:38px;border-radius:10px;display:grid;place-items:center;flex:none}
        .steps{list-style:none;margin:0;padding:0;display:grid;gap:12px}
        .steps li{display:flex;align-items:center;gap:12px}
        .steps .tick{width:24px;height:24px;border-radius:50%;display:grid;place-items:center;flex:none;border:2px solid #cbd5e1;color:transparent}
        .steps .tick .ic{width:14px;height:14px}
        .steps li.done .tick{background:var(--green);border-color:var(--green);color:#fff}
        .steps li.done span{color:var(--muted);text-decoration:line-through}
        .pipeline{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:14px;margin-bottom:20px}
        .pipe{background:#fff;border:1px solid var(--line);border-radius:12px;padding:14px 16px;box-shadow:var(--shadow);display:flex;align-items:center;gap:12px}
        .pipe b{font-size:22px;letter-spacing:-.02em;line-height:1}
        .pipe small{display:block;color:var(--muted);font-size:12px;margin-top:2px}

        /* ---------- login ---------- */
        body.auth{background:#fff}
        .auth-wrap{display:grid;grid-template-columns:minmax(0,1.1fr) minmax(0,1fr);min-height:100vh}
        .auth-art{position:relative;overflow:hidden;color:#fff;padding:56px;display:flex;flex-direction:column;justify-content:space-between;
        background:radial-gradient(900px 500px at 10% 0%,rgba(99,102,241,.55),transparent 60%),radial-gradient(700px 500px at 100% 100%,rgba(37,99,235,.45),transparent 60%),linear-gradient(160deg,#0b1226,#131c36)}
        .auth-art:before,.auth-art:after{content:"";position:absolute;border-radius:50%;border:1px solid rgba(255,255,255,.08)}
        .auth-art:before{width:520px;height:520px;right:-180px;top:-160px}
        .auth-art:after{width:360px;height:360px;left:-120px;bottom:-120px}
        .auth-art .brand{padding:0;position:relative;z-index:1}
        .auth-art h2{font-size:38px;line-height:1.15;letter-spacing:-.03em;max-width:480px;position:relative;z-index:1}
        .auth-art p.lead{color:#b9c4e3;margin-top:14px;max-width:460px;font-size:16px;line-height:1.6;position:relative;z-index:1}
        .feats{list-style:none;margin:30px 0 0;padding:0;display:grid;gap:14px;position:relative;z-index:1}
        .feats li{display:flex;align-items:center;gap:12px;color:#dbe3f7}
        .feats .bubble{width:34px;height:34px;border-radius:10px;background:rgba(255,255,255,.10);display:grid;place-items:center;flex:none}
        .auth-art small{color:#7f8db3;position:relative;z-index:1}
        .auth-form{display:grid;place-items:center;padding:40px 24px;background:#f8f9fd}
        .auth-card{width:100%;max-width:400px}
        .auth-card h1{font-size:28px;letter-spacing:-.02em}
        .auth-card .sub{color:var(--muted);margin:6px 0 26px}
        .auth-card .field{margin-bottom:16px}
        .auth-card input{padding:12px 14px;font-size:15px;width:100%}
        .auth-card .btn-primary{width:100%;padding:13px;font-size:15px;margin-top:6px}
        .pw{position:relative}
        .pw input{padding-right:64px}
        .pw button{position:absolute;right:8px;top:50%;transform:translateY(-50%);background:none;border:0;color:var(--primary);font-weight:600;font-size:13px;cursor:pointer;padding:6px}
        .auth-mobile-brand{display:none}

        /* ---------- responsive ---------- */
        @media (max-width:1100px){.g4{grid-template-columns:repeat(2,minmax(0,1fr))}.g-6-4,.g-4-6{grid-template-columns:minmax(0,1fr)}}
        @media (max-width:900px){
        .sidebar{transform:translateX(-100%);box-shadow:none}
        body.nav-open .sidebar{transform:none;box-shadow:0 0 60px rgba(0,0,0,.45)}
        .overlay{display:block;position:fixed;inset:0;background:rgba(2,6,23,.5);z-index:30;opacity:0;pointer-events:none;transition:opacity .25s}
        body.nav-open .overlay{opacity:1;pointer-events:auto}
        .main{margin-left:0}
        .menu-btn{display:inline-flex}
        .topbar{padding:12px 16px}
        .content{padding:20px 16px 40px}
        .auth-wrap{grid-template-columns:1fr}
        .auth-art{display:none}
        .auth-mobile-brand{display:flex;color:var(--ink);padding:0 0 28px}
        .auth-mobile-brand small{color:var(--muted)}
        .inline-form,.inline-form.iv{grid-template-columns:1fr 1fr}
        .pipeline{grid-template-columns:repeat(2,minmax(0,1fr))}
        }
        @media (max-width:600px){
        .g4,.g2,.actions,.fgrid{grid-template-columns:minmax(0,1fr)}
        .inline-form,.inline-form.iv{grid-template-columns:1fr}
        .page-head h1{font-size:22px}
        .top-right .date{display:none}
        .search{max-width:none;flex-basis:100%}
        .toolbar .count{margin-left:0;flex-basis:100%}
        .donut-wrap{justify-content:center}
        .cols{gap:8px}
        .card{padding:18px}
        .form-actions .btn{flex:1}
        }
        @media (prefers-reduced-motion:reduce){*{animation:none!important;transition:none!important}}
        @media print{.sidebar,.topbar,.page-actions,.overlay,.toolbar{display:none!important}.main{margin:0}body{background:#fff}.card,.stat{box-shadow:none}}
        """;

    // =====================================================================
    //  SMALL SCRIPT (progressive enhancement only)
    // =====================================================================

    static final String JS = """
        (function(){
          var body=document.body;
          var mb=document.getElementById('menuBtn');
          if(mb){mb.addEventListener('click',function(){body.classList.toggle('nav-open');});}
          var ov=document.getElementById('overlay');
          if(ov){ov.addEventListener('click',function(){body.classList.remove('nav-open');});}
          document.addEventListener('keydown',function(e){if(e.key==='Escape'){body.classList.remove('nav-open');}});

          var inputs=document.querySelectorAll('[data-filter]');
          for(var i=0;i<inputs.length;i++){(function(inp){
            var t=document.getElementById(inp.getAttribute('data-filter'));
            if(!t){return;}
            inp.addEventListener('input',function(){
              var q=inp.value.toLowerCase().trim();var shown=0;
              var rows=t.querySelectorAll('tbody tr');
              for(var r=0;r<rows.length;r++){
                var ok=rows[r].textContent.toLowerCase().indexOf(q)>-1;
                rows[r].style.display=ok?'':'none';
                if(ok){shown++;}
              }
              var e=document.getElementById(t.id+'-empty');
              if(e){e.hidden=shown>0;}
            });
          })(inputs[i]);}

          var fl=document.querySelectorAll('.flash button');
          for(var f=0;f<fl.length;f++){fl[f].addEventListener('click',function(){var p=this.parentNode;p.parentNode.removeChild(p);});}
          var ok=document.querySelector('.flash.ok');
          if(ok){setTimeout(function(){if(ok.parentNode){ok.style.display='none';}},6000);}

          var now=new Date();
          function two(n){return n<10?'0'+n:''+n;}
          var today=now.getFullYear()+'-'+two(now.getMonth()+1)+'-'+two(now.getDate());
          var days=['Sunday','Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'];
          var months=['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
          var d=document.querySelectorAll('[data-today]');
          for(var k=0;k<d.length;k++){d[k].textContent=days[now.getDay()]+', '+now.getDate()+' '+months[now.getMonth()]+' '+now.getFullYear();}
          var g=document.querySelectorAll('[data-greet]');
          var h=now.getHours();var gr=h<12?'Good morning':(h<17?'Good afternoon':'Good evening');
          for(var n=0;n<g.length;n++){g[n].textContent=gr+', Admin';}
          var dt=document.querySelectorAll('[data-date]');
          for(var x=0;x<dt.length;x++){
            var v=dt[x].getAttribute('data-date');
            if(v===today){dt[x].textContent='Today';dt[x].className='pill lo';}
            else if(v>today){dt[x].textContent='Upcoming';dt[x].className='pill mid';}
            else{dt[x].textContent='Completed';dt[x].className='pill';}
          }
          var pw=document.getElementById('pwToggle');
          if(pw){pw.addEventListener('click',function(){
            var f=document.getElementById('password');
            var show=f.type==='password';f.type=show?'text':'password';pw.textContent=show?'Hide':'Show';
          });}
        })();
        """;

    // =====================================================================
    //  ICONS (inline SVG paths, Feather-style, no external files)
    // =====================================================================

    private static final String IC_DASH = "<rect x='3' y='3' width='7' height='7' rx='1.5'/><rect x='14' y='3' width='7' height='7' rx='1.5'/>"
            + "<rect x='14' y='14' width='7' height='7' rx='1.5'/><rect x='3' y='14' width='7' height='7' rx='1.5'/>";
    private static final String IC_USERS = "<path d='M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2'/><circle cx='9' cy='7' r='4'/>"
            + "<path d='M23 21v-2a4 4 0 0 0-3-3.87'/><path d='M16 3.13a4 4 0 0 1 0 7.75'/>";
    private static final String IC_BRIEFCASE = "<rect x='2' y='7' width='20' height='14' rx='2'/><path d='M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16'/>";
    private static final String IC_FILE = "<path d='M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z'/><polyline points='14 2 14 8 20 8'/>"
            + "<line x1='16' y1='13' x2='8' y2='13'/><line x1='16' y1='17' x2='8' y2='17'/>";
    private static final String IC_CAL = "<rect x='3' y='4' width='18' height='18' rx='2'/><line x1='16' y1='2' x2='16' y2='6'/>"
            + "<line x1='8' y1='2' x2='8' y2='6'/><line x1='3' y1='10' x2='21' y2='10'/>";
    private static final String IC_CHART = "<line x1='18' y1='20' x2='18' y2='10'/><line x1='12' y1='20' x2='12' y2='4'/><line x1='6' y1='20' x2='6' y2='14'/>";
    private static final String IC_LOGOUT = "<path d='M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4'/><polyline points='16 17 21 12 16 7'/><line x1='21' y1='12' x2='9' y2='12'/>";
    private static final String IC_PLUS = "<line x1='12' y1='5' x2='12' y2='19'/><line x1='5' y1='12' x2='19' y2='12'/>";
    private static final String IC_SEARCH = "<circle cx='11' cy='11' r='8'/><line x1='21' y1='21' x2='16.65' y2='16.65'/>";
    private static final String IC_MENU = "<line x1='3' y1='6' x2='21' y2='6'/><line x1='3' y1='12' x2='21' y2='12'/><line x1='3' y1='18' x2='21' y2='18'/>";
    private static final String IC_CHECK = "<polyline points='20 6 9 17 4 12'/>";
    private static final String IC_AWARD = "<circle cx='12' cy='8' r='7'/><polyline points='8.21 13.89 7 23 12 20 17 23 15.79 13.88'/>";
    private static final String IC_TARGET = "<circle cx='12' cy='12' r='10'/><circle cx='12' cy='12' r='6'/><circle cx='12' cy='12' r='2'/>";
    private static final String IC_PRINT = "<polyline points='6 9 6 2 18 2 18 9'/><path d='M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2'/><rect x='6' y='14' width='12' height='8'/>";
    private static final String IC_GRAD = "<path d='M22 10 12 5 2 10l10 5 10-5z'/><path d='M6 12v5c3 2.5 9 2.5 12 0v-5'/>";
    private static final String IC_SHIELD = "<path d='M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z'/>";
    private static final String IC_TREND = "<polyline points='23 6 13.5 15.5 8.5 10.5 1 18'/><polyline points='17 6 23 6 23 12'/>";
    private static final String IC_CLOCK = "<circle cx='12' cy='12' r='10'/><polyline points='12 6 12 12 16 14'/>";

    private static String icon(String inner) {
        return "<svg class=\"ic\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" "
                + "stroke-linecap=\"round\" stroke-linejoin=\"round\" aria-hidden=\"true\">" + inner + "</svg>";
    }

    // =====================================================================
    //  HELPERS
    // =====================================================================

    public static String esc(Object o) {
        if (o == null) {
            return "";
        }
        return o.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String num(double d) {
        return String.format(Locale.ROOT, "%.2f", d);
    }

    private static String pct(int part, int whole) {
        return whole == 0 ? "0.0%" : String.format(Locale.ROOT, "%.1f%%", part * 100.0 / whole);
    }

    /** Whole-number percentage 0..100 for CSS widths and the donut. */
    private static int pctInt(int part, int whole) {
        if (whole <= 0) {
            return 0;
        }
        return (int) Math.max(0, Math.min(100, Math.round(part * 100.0 / whole)));
    }

    private static String opt(String value, String label, boolean selected) {
        return "<option value=\"" + esc(value) + "\"" + (selected ? " selected" : "") + ">" + esc(label) + "</option>";
    }

    private static String badge(String status) {
        return "<span class=\"badge s-" + esc(status) + "\"><i></i>" + esc(status) + "</span>";
    }

    private static String initials(String name) {
        String n = nz(name).trim();
        if (n.isEmpty()) {
            return "?";
        }
        String[] parts = n.split("\\s+");
        String a = parts[0].substring(0, 1);
        String b = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (a + b).toUpperCase(Locale.ROOT);
    }

    private static int tone(String name) {
        return Math.abs(nz(name).hashCode() % 6);
    }

    private static String avatar(String name) {
        return "<span class=\"avatar av" + tone(name) + "\">" + esc(initials(name)) + "</span>";
    }

    private static String cgpaPill(double cgpa) {
        String cls = cgpa >= 8.0 ? "hi" : (cgpa >= 7.0 ? "mid" : "lo");
        return "<span class=\"pill " + cls + "\">" + num(cgpa) + "</span>";
    }

    private static String btnLink(String href, String label, String cls, String iconPaths) {
        return "<a class=\"" + cls + "\" href=\"" + href + "\">" + (iconPaths == null ? "" : icon(iconPaths)) + esc(label) + "</a>";
    }

    private static String pageHead(String title, String subtitle, String actions) {
        return "<div class=\"page-head\"><div><h1>" + esc(title) + "</h1><p>" + esc(subtitle) + "</p></div>"
                + "<div class=\"page-actions\">" + actions + "</div></div>";
    }

    private static String stat(String tone, String iconPaths, Object value, String label, String hint, String hintClass) {
        return "<div class=\"stat\"><div class=\"bubble " + tone + "\">" + icon(iconPaths) + "</div><div>"
                + "<div class=\"num\">" + esc(value) + "</div><div class=\"lbl\">" + esc(label) + "</div>"
                + (hint == null ? "" : "<div class=\"hint " + hintClass + "\">" + esc(hint) + "</div>") + "</div></div>";
    }

    private static String emptyState(String iconPaths, String title, String text, String actionHtml) {
        return "<div class=\"empty-state\"><div class=\"ring\">" + icon(iconPaths) + "</div><b>" + esc(title) + "</b><span>"
                + esc(text) + "</span>" + (actionHtml == null ? "" : "<div>" + actionHtml + "</div>") + "</div>";
    }

    private static String deleteForm(String action, int id, String question) {
        return "<form class=\"inline\" method=\"post\" action=\"" + action + "\" onsubmit=\"return confirm('"
                + question + "')\"><input type=\"hidden\" name=\"id\" value=\"" + id
                + "\"><button class=\"btn btn-sm btn-danger\" type=\"submit\">Delete</button></form>";
    }

    private static String donut(int percent, String centerValue, String centerLabel) {
        return "<div class=\"donut\" style=\"--p:" + percent + "\" role=\"img\" aria-label=\"" + esc(centerValue) + " " + esc(centerLabel)
                + "\"><span><b>" + esc(centerValue) + "</b><em>" + esc(centerLabel) + "</em></span></div>";
    }

    // =====================================================================
    //  LAYOUT
    // =====================================================================

    public static String layout(String title, String active, String msg, String err, String body) {
        String[][] main = {{"dash", "/", "Dashboard", IC_DASH}};
        String[][] manage = {
            {"students", "/students", "Students", IC_USERS}, {"companies", "/companies", "Companies", IC_BRIEFCASE},
            {"applications", "/applications", "Applications", IC_FILE}, {"interviews", "/interviews", "Interviews", IC_CAL}
        };
        String[][] insights = {{"reports", "/reports", "Reports", IC_CHART}};

        StringBuilder b = new StringBuilder();
        b.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">")
         .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
         .append("<title>").append(esc(title)).append(" - Placement Tracker</title>")
         .append("<style>").append(CSS).append("</style></head><body>")
         .append("<div class=\"overlay\" id=\"overlay\"></div>")
         .append("<aside class=\"sidebar\" id=\"sidebar\"><div class=\"brand\"><div class=\"logo\">").append(icon(IC_GRAD))
         .append("</div><div><b>Placement Tracker</b><small>Campus placement suite</small></div></div><nav class=\"nav\">");
        navGroup(b, null, main, active);
        navGroup(b, "Manage", manage, active);
        navGroup(b, "Insights", insights, active);
        b.append("</nav><div class=\"side-foot\"><span class=\"avatar av0\">AD</span><div class=\"who\"><b>Administrator</b>")
         .append("<small>Placement cell</small></div><a class=\"out\" href=\"/logout\" title=\"Logout\" aria-label=\"Logout\">")
         .append(icon(IC_LOGOUT)).append("</a></div></aside>");

        b.append("<div class=\"main\"><header class=\"topbar\"><button class=\"menu-btn\" id=\"menuBtn\" type=\"button\" aria-label=\"Open menu\">")
         .append(icon(IC_MENU)).append("</button><div class=\"crumbs\">Placement Tracker / <b>").append(esc(title))
         .append("</b></div><div class=\"top-right\"><span class=\"date\" data-today></span></div></header><main class=\"content\">");
        if (msg != null && !msg.isEmpty()) {
            b.append("<div class=\"flash ok\" role=\"status\">").append(icon(IC_CHECK)).append("<span>").append(esc(msg))
             .append("</span><button type=\"button\" aria-label=\"Dismiss\">&times;</button></div>");
        }
        if (err != null && !err.isEmpty()) {
            b.append("<div class=\"flash err\" role=\"alert\"><span>").append(esc(err))
             .append("</span><button type=\"button\" aria-label=\"Dismiss\">&times;</button></div>");
        }
        b.append(body).append("</main></div><script>").append(JS).append("</script></body></html>");
        return b.toString();
    }

    private static void navGroup(StringBuilder b, String label, String[][] items, String active) {
        if (label != null) {
            b.append("<div class=\"nav-label\">").append(label).append("</div>");
        }
        for (String[] it : items) {
            boolean on = it[0].equals(active);
            b.append("<a href=\"").append(it[1]).append("\"").append(on ? " class=\"on\" aria-current=\"page\"" : "").append(">")
             .append(icon(it[3])).append(it[2]).append("</a>");
        }
    }

    // =====================================================================
    //  LOGIN
    // =====================================================================

    public static String loginPage(String err) {
        StringBuilder b = new StringBuilder();
        b.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">")
         .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
         .append("<title>Sign in - Placement Tracker</title><style>").append(CSS).append("</style></head><body class=\"auth\">")
         .append("<div class=\"auth-wrap\"><section class=\"auth-art\"><div class=\"brand\"><div class=\"logo\">").append(icon(IC_GRAD))
         .append("</div><div><b>Placement Tracker</b><small>Campus placement suite</small></div></div>")
         .append("<div><h2>Run your entire placement season from one dashboard.</h2>")
         .append("<p class=\"lead\">Track students, companies, applications and interviews, and see placement results update in real time.</p>")
         .append("<ul class=\"feats\">")
         .append("<li><span class=\"bubble\">").append(icon(IC_USERS)).append("</span>Student profiles with CGPA based eligibility</li>")
         .append("<li><span class=\"bubble\">").append(icon(IC_TREND)).append("</span>Application pipeline from Applied to Selected</li>")
         .append("<li><span class=\"bubble\">").append(icon(IC_CHART)).append("</span>Company and branch wise placement reports</li>")
         .append("</ul></div><small>&copy; Placement Tracker. Built with Java, JDBC and MySQL.</small></section>")
         .append("<section class=\"auth-form\"><div class=\"auth-card\"><div class=\"brand auth-mobile-brand\"><div class=\"logo\">")
         .append(icon(IC_GRAD)).append("</div><div><b>Placement Tracker</b><small>Campus placement suite</small></div></div>")
         .append("<h1>Welcome back</h1><p class=\"sub\">Sign in to the admin console to continue.</p>");
        if (err != null && !err.isEmpty()) {
            b.append("<div class=\"flash err\" role=\"alert\"><span>").append(esc(err)).append("</span></div>");
        }
        b.append("<form method=\"post\" action=\"/login\">")
         .append("<div class=\"field\"><label for=\"username\">Username</label>")
         .append("<input id=\"username\" name=\"username\" required autofocus autocomplete=\"username\" placeholder=\"Enter your username\"></div>")
         .append("<div class=\"field\"><label for=\"password\">Password</label><div class=\"pw\">")
         .append("<input id=\"password\" name=\"password\" type=\"password\" required autocomplete=\"current-password\" placeholder=\"Enter your password\">")
         .append("<button type=\"button\" id=\"pwToggle\">Show</button></div></div>")
         .append("<button class=\"btn btn-primary\" type=\"submit\">Sign in</button></form></div></section></div>")
         .append("<script>").append(JS).append("</script></body></html>");
        return b.toString();
    }

    // =====================================================================
    //  DASHBOARD
    // =====================================================================

    public static String dashboardBody(Summary s) {
        int placedPct = pctInt(s.placed(), s.students());
        int notPlaced = Math.max(0, s.students() - s.placed());
        double perStudent = s.students() == 0 ? 0 : (double) s.applications() / s.students();

        StringBuilder b = new StringBuilder();
        b.append("<div class=\"page-head\"><div><h1 data-greet>Welcome back</h1>")
         .append("<p>Here is what is happening in your placement drive today.</p></div><div class=\"page-actions\">")
         .append(btnLink("/students/form", "Add student", "btn", IC_PLUS))
         .append(btnLink("/companies/form", "Add company", "btn btn-primary", IC_PLUS)).append("</div></div>");

        b.append("<div class=\"grid g4\">")
         .append(stat("t-indigo", IC_USERS, s.students(), "Total students", null, ""))
         .append(stat("t-blue", IC_BRIEFCASE, s.companies(), "Companies visiting", null, ""))
         .append(stat("t-amber", IC_FILE, s.applications(), "Applications", String.format(Locale.ROOT, "%.1f per student", perStudent), "mute"))
         .append(stat("t-green", IC_AWARD, s.placed(), "Students placed", pct(s.placed(), s.students()) + " placement rate", "good"))
         .append("</div>");

        b.append("<div class=\"grid g-6-4\"><div class=\"card\"><div class=\"card-head\"><div><h2>Placement progress</h2>")
         .append("<p class=\"sub\">Students with at least one offer</p></div>")
         .append(btnLink("/reports", "Full report", "btn btn-sm", null)).append("</div>")
         .append("<div class=\"donut-wrap\">").append(donut(placedPct, pct(s.placed(), s.students()), "placed"))
         .append("<div class=\"legend\"><div><i style=\"background:#4f46e5\"></i>Placed<b>").append(s.placed()).append("</b></div>")
         .append("<div><i style=\"background:#e8ebf5\"></i>Yet to be placed<b>").append(notPlaced).append("</b></div>")
         .append("<div><i style=\"background:#2563eb\"></i>Total students<b>").append(s.students()).append("</b></div></div></div>")
         .append("<div style=\"margin-top:24px\"><div class=\"kv\" style=\"border:0;padding:0\"><span>Placement rate</span><b>")
         .append(pct(s.placed(), s.students())).append("</b></div><div class=\"progress\"><i style=\"width:").append(placedPct)
         .append("%\"></i></div></div></div>");

        b.append("<div class=\"card\"><div class=\"card-head\"><div><h2>Quick actions</h2><p class=\"sub\">Jump straight to common tasks</p></div></div>")
         .append("<div class=\"actions\">")
         .append(action("/students/form", "Add student", "t-indigo", IC_USERS))
         .append(action("/companies/form", "Add company", "t-blue", IC_BRIEFCASE))
         .append(action("/applications", "Applications", "t-amber", IC_FILE))
         .append(action("/interviews", "Interviews", "t-rose", IC_CAL))
         .append("</div></div></div>");

        b.append("<div class=\"card\"><div class=\"card-head\"><div><h2>Setup checklist</h2>")
         .append("<p class=\"sub\">Complete these steps to run a full placement cycle</p></div></div><ul class=\"steps\">")
         .append(step(s.students() > 0, "Add students to the system", "/students/form"))
         .append(step(s.companies() > 0, "Add visiting companies and their eligibility criteria", "/companies/form"))
         .append(step(s.applications() > 0, "Record student applications", "/applications"))
         .append(step(s.placed() > 0, "Mark the first student as Selected", "/applications"))
         .append("</ul></div>");
        return b.toString();
    }

    private static String action(String href, String label, String tone, String iconPaths) {
        return "<a class=\"action\" href=\"" + href + "\"><span class=\"bubble " + tone + "\">" + icon(iconPaths) + "</span>" + esc(label) + "</a>";
    }

    private static String step(boolean done, String text, String href) {
        return "<li class=\"" + (done ? "done" : "") + "\"><span class=\"tick\">" + icon(IC_CHECK) + "</span><span>"
                + (done ? esc(text) : "<a href=\"" + href + "\">" + esc(text) + "</a>") + "</span></li>";
    }

    // =====================================================================
    //  STUDENTS
    // =====================================================================

    public static String studentsBody(List<Student> list, List<String> branches, String q, String branch) {
        q = nz(q);
        branch = nz(branch);
        StringBuilder b = new StringBuilder();
        b.append(pageHead("Students", "Manage student profiles, branches and CGPA records.",
                btnLink("/students/form", "Add student", "btn btn-primary", IC_PLUS)));
        b.append("<div class=\"card table-card\"><form class=\"toolbar\" method=\"get\" action=\"/students\">")
         .append("<div class=\"search\">").append(icon(IC_SEARCH))
         .append("<input type=\"search\" name=\"q\" placeholder=\"Search by name or email\" value=\"").append(esc(q))
         .append("\" data-filter=\"t-students\" autocomplete=\"off\" aria-label=\"Search students\"></div>")
         .append("<select name=\"branch\" aria-label=\"Filter by branch\"><option value=\"\">All branches</option>");
        for (String br : branches) {
            b.append(opt(br, br, br.equals(branch)));
        }
        b.append("</select><button class=\"btn btn-primary\" type=\"submit\">Search</button>");
        if (!q.isEmpty() || !branch.isEmpty()) {
            b.append("<a class=\"btn btn-ghost\" href=\"/students\">Clear</a>");
        }
        b.append("<span class=\"count\">").append(list.size()).append(list.size() == 1 ? " student" : " students").append("</span></form>");

        if (list.isEmpty()) {
            b.append(emptyState(IC_USERS, "No students found", "Try a different search, or add a new student.",
                    btnLink("/students/form", "Add student", "btn btn-primary", IC_PLUS)));
            return b.append("</div>").toString();
        }
        b.append("<div class=\"table-wrap\"><table class=\"tbl\" id=\"t-students\"><thead><tr><th>Student</th><th>Branch</th>")
         .append("<th>CGPA</th><th>Year</th><th class=\"r\">Actions</th></tr></thead><tbody>");
        for (Student s : list) {
            b.append("<tr><td><div class=\"cell-user\">").append(avatar(s.name())).append("<div><b>").append(esc(s.name()))
             .append("</b><small>").append(esc(s.email())).append("</small></div></div></td>")
             .append("<td><span class=\"pill\">").append(esc(s.branch())).append("</span></td><td>").append(cgpaPill(s.cgpa()))
             .append("</td><td class=\"nowrap\">Year ").append(s.year()).append("</td><td><div class=\"row-actions\">")
             .append("<a class=\"btn btn-sm\" href=\"/students/form?id=").append(s.id()).append("\">Edit</a>")
             .append(deleteForm("/students/delete", s.id(), "Delete this student and all their applications?"))
             .append("</div></td></tr>");
        }
        b.append("</tbody></table></div><div class=\"empty-state\" id=\"t-students-empty\" hidden><b>No matching students</b>")
         .append("<span>Nothing on this page matches your search.</span></div></div>");
        return b.toString();
    }

    public static String studentForm(Student s) {
        boolean isNew = s == null;
        StringBuilder b = new StringBuilder();
        b.append(pageHead(isNew ? "Add student" : "Edit student",
                isNew ? "Create a new student profile." : "Update this student's details.",
                btnLink("/students", "Back to students", "btn", null)));
        b.append("<div class=\"card form-card\"><form method=\"post\" action=\"/students/save\">")
         .append("<input type=\"hidden\" name=\"id\" value=\"").append(isNew ? 0 : s.id()).append("\"><div class=\"fgrid\">")
         .append("<div class=\"field full\"><label for=\"f-name\">Full name</label><input id=\"f-name\" name=\"name\" required maxlength=\"100\" placeholder=\"e.g. Aarav Sharma\" value=\"")
         .append(isNew ? "" : esc(s.name())).append("\"></div>")
         .append("<div class=\"field full\"><label for=\"f-email\">Email</label><input id=\"f-email\" name=\"email\" type=\"email\" required maxlength=\"120\" placeholder=\"name@college.edu\" value=\"")
         .append(isNew ? "" : esc(s.email())).append("\"></div>")
         .append("<div class=\"field\"><label for=\"f-branch\">Branch</label><input id=\"f-branch\" name=\"branch\" list=\"branches\" required maxlength=\"20\" placeholder=\"e.g. CSE\" value=\"")
         .append(isNew ? "" : esc(s.branch())).append("\">")
         .append("<datalist id=\"branches\"><option value=\"CSE\"><option value=\"IT\"><option value=\"ECE\">")
         .append("<option value=\"EEE\"><option value=\"MECH\"><option value=\"CIVIL\"></datalist></div>")
         .append("<div class=\"field\"><label for=\"f-year\">Year of study</label><select id=\"f-year\" name=\"study_year\">");
        for (int y = 1; y <= 4; y++) {
            b.append(opt(String.valueOf(y), "Year " + y, !isNew ? s.year() == y : y == 3));
        }
        b.append("</select></div>")
         .append("<div class=\"field\"><label for=\"f-cgpa\">CGPA</label><input id=\"f-cgpa\" name=\"cgpa\" type=\"number\" step=\"0.01\" min=\"0\" max=\"10\" required placeholder=\"0 to 10\" value=\"")
         .append(isNew ? "" : num(s.cgpa())).append("\"><small>Used for company eligibility checks.</small></div></div>")
         .append("<div class=\"form-actions\"><button class=\"btn btn-primary\" type=\"submit\">Save student</button>")
         .append("<a class=\"btn\" href=\"/students\">Cancel</a></div></form></div>");
        return b.toString();
    }

    // =====================================================================
    //  COMPANIES
    // =====================================================================

    public static String companiesBody(List<Company> list) {
        StringBuilder b = new StringBuilder();
        b.append(pageHead("Companies", "Recruiters, roles, packages and eligibility criteria.",
                btnLink("/companies/form", "Add company", "btn btn-primary", IC_PLUS)));
        b.append("<div class=\"card table-card\"><div class=\"toolbar\"><div class=\"search\">").append(icon(IC_SEARCH))
         .append("<input type=\"search\" placeholder=\"Search companies or roles\" data-filter=\"t-companies\" autocomplete=\"off\" aria-label=\"Search companies\"></div>")
         .append("<span class=\"count\">").append(list.size()).append(list.size() == 1 ? " company" : " companies").append("</span></div>");
        if (list.isEmpty()) {
            b.append(emptyState(IC_BRIEFCASE, "No companies yet", "Add the first recruiter to start collecting applications.",
                    btnLink("/companies/form", "Add company", "btn btn-primary", IC_PLUS)));
            return b.append("</div>").toString();
        }
        b.append("<div class=\"table-wrap\"><table class=\"tbl\" id=\"t-companies\"><thead><tr><th>Company</th><th>Role</th>")
         .append("<th>Package (LPA)</th><th>Min CGPA</th><th class=\"r\">Actions</th></tr></thead><tbody>");
        for (Company c : list) {
            b.append("<tr><td><div class=\"cell-user\"><span class=\"company-logo av").append(tone(c.name())).append("\">")
             .append(esc(initials(c.name()).substring(0, 1))).append("</span><div><b>").append(esc(c.name()))
             .append("</b></div></div></td><td>").append(esc(c.role())).append("</td><td><span class=\"pill pkg\">")
             .append(num(c.packageLpa())).append(" LPA</span></td><td>").append(num(c.minCgpa()))
             .append("</td><td><div class=\"row-actions\"><a class=\"btn btn-sm\" href=\"/companies/form?id=").append(c.id()).append("\">Edit</a>")
             .append(deleteForm("/companies/delete", c.id(), "Delete this company and its applications?"))
             .append("</div></td></tr>");
        }
        b.append("</tbody></table></div><div class=\"empty-state\" id=\"t-companies-empty\" hidden><b>No matching companies</b>")
         .append("<span>Nothing on this page matches your search.</span></div></div>");
        return b.toString();
    }

    public static String companyForm(Company c) {
        boolean isNew = c == null;
        StringBuilder b = new StringBuilder();
        b.append(pageHead(isNew ? "Add company" : "Edit company",
                isNew ? "Register a recruiter and its eligibility criteria." : "Update this company's details.",
                btnLink("/companies", "Back to companies", "btn", null)));
        b.append("<div class=\"card form-card\"><form method=\"post\" action=\"/companies/save\">")
         .append("<input type=\"hidden\" name=\"id\" value=\"").append(isNew ? 0 : c.id()).append("\"><div class=\"fgrid\">")
         .append("<div class=\"field\"><label for=\"f-name\">Company name</label><input id=\"f-name\" name=\"name\" required maxlength=\"100\" placeholder=\"e.g. Zoho\" value=\"")
         .append(isNew ? "" : esc(c.name())).append("\"></div>")
         .append("<div class=\"field\"><label for=\"f-role\">Role offered</label><input id=\"f-role\" name=\"role\" required maxlength=\"100\" placeholder=\"e.g. Software Developer\" value=\"")
         .append(isNew ? "" : esc(c.role())).append("\"></div>")
         .append("<div class=\"field\"><label for=\"f-pkg\">Package (LPA)</label><input id=\"f-pkg\" name=\"package_lpa\" type=\"number\" step=\"0.01\" min=\"0\" required placeholder=\"e.g. 6.5\" value=\"")
         .append(isNew ? "" : num(c.packageLpa())).append("\"></div>")
         .append("<div class=\"field\"><label for=\"f-min\">Minimum CGPA required</label><input id=\"f-min\" name=\"min_cgpa\" type=\"number\" step=\"0.01\" min=\"0\" max=\"10\" required placeholder=\"0 to 10\" value=\"")
         .append(isNew ? "" : num(c.minCgpa())).append("\"><small>Students below this CGPA cannot apply.</small></div></div>")
         .append("<div class=\"form-actions\"><button class=\"btn btn-primary\" type=\"submit\">Save company</button>")
         .append("<a class=\"btn\" href=\"/companies\">Cancel</a></div></form></div>");
        return b.toString();
    }

    // =====================================================================
    //  APPLICATIONS
    // =====================================================================

    public static String applicationsBody(List<Application> list, List<Student> students,
                                          List<Company> companies, String status, int companyId) {
        status = nz(status);
        StringBuilder b = new StringBuilder();
        b.append(pageHead("Applications", "Track every student application through the hiring pipeline.", ""));

        b.append("<div class=\"card\"><div class=\"card-head\"><div><h2>New application</h2>")
         .append("<p class=\"sub\">Eligibility is checked against the company's minimum CGPA.</p></div></div>")
         .append("<form class=\"inline-form\" method=\"post\" action=\"/applications/apply\">")
         .append("<div class=\"field\"><label for=\"a-student\">Student</label><select id=\"a-student\" name=\"student_id\" required><option value=\"\">Select student</option>");
        for (Student s : students) {
            b.append(opt(String.valueOf(s.id()), s.name() + " (" + s.branch() + ", CGPA " + num(s.cgpa()) + ")", false));
        }
        b.append("</select></div><div class=\"field\"><label for=\"a-company\">Company</label><select id=\"a-company\" name=\"company_id\" required><option value=\"\">Select company</option>");
        for (Company c : companies) {
            b.append(opt(String.valueOf(c.id()), c.name() + " (min CGPA " + num(c.minCgpa()) + ")", false));
        }
        b.append("</select></div><button class=\"btn btn-primary\" type=\"submit\">Apply</button></form></div>");

        b.append("<div class=\"pipeline\">");
        for (String st : ApplicationDao.STATUSES) {
            int n = 0;
            for (Application a : list) {
                if (st.equals(a.status())) {
                    n++;
                }
            }
            b.append("<div class=\"pipe\">").append(badge(st)).append("<div><b>").append(n).append("</b><small>in this view</small></div></div>");
        }
        b.append("</div>");

        b.append("<div class=\"card table-card\"><form class=\"toolbar\" method=\"get\" action=\"/applications\">")
         .append("<div class=\"search\">").append(icon(IC_SEARCH))
         .append("<input type=\"search\" placeholder=\"Search student or company\" data-filter=\"t-apps\" autocomplete=\"off\" aria-label=\"Search applications\"></div>")
         .append("<select name=\"status\" aria-label=\"Filter by status\"><option value=\"\">All statuses</option>");
        for (String st : ApplicationDao.STATUSES) {
            b.append(opt(st, st, st.equals(status)));
        }
        b.append("</select><select name=\"company\" aria-label=\"Filter by company\"><option value=\"0\">All companies</option>");
        for (Company c : companies) {
            b.append(opt(String.valueOf(c.id()), c.name(), c.id() == companyId));
        }
        b.append("</select><button class=\"btn btn-primary\" type=\"submit\">Filter</button>");
        if (!status.isEmpty() || companyId != 0) {
            b.append("<a class=\"btn btn-ghost\" href=\"/applications\">Clear</a>");
        }
        b.append("<span class=\"count\">").append(list.size()).append(list.size() == 1 ? " application" : " applications").append("</span></form>");

        if (list.isEmpty()) {
            b.append(emptyState(IC_FILE, "No applications match", "Change the filters or record a new application above.", null));
            return b.append("</div>").toString();
        }
        b.append("<div class=\"table-wrap\"><table class=\"tbl\" id=\"t-apps\"><thead><tr><th>Student</th><th>Company</th><th>Applied on</th>")
         .append("<th>Status</th><th>Change status</th><th class=\"r\"></th></tr></thead><tbody>");
        for (Application a : list) {
            b.append("<tr><td><div class=\"cell-user\">").append(avatar(a.studentName())).append("<div><b>").append(esc(a.studentName()))
             .append("</b></div></div></td><td>").append(esc(a.companyName())).append("</td><td class=\"nowrap\">").append(esc(a.appliedOn()))
             .append("</td><td>").append(badge(a.status()))
             .append("</td><td><form class=\"inline\" method=\"post\" action=\"/applications/status\">")
             .append("<input type=\"hidden\" name=\"id\" value=\"").append(a.id()).append("\"><select name=\"status\" aria-label=\"New status\">");
            for (String st : ApplicationDao.STATUSES) {
                b.append(opt(st, st, st.equals(a.status())));
            }
            b.append("</select><button class=\"btn btn-sm\" type=\"submit\">Update</button></form></td><td><div class=\"row-actions\">")
             .append(deleteForm("/applications/delete", a.id(), "Delete this application?"))
             .append("</div></td></tr>");
        }
        b.append("</tbody></table></div><div class=\"empty-state\" id=\"t-apps-empty\" hidden><b>No matching applications</b>")
         .append("<span>Nothing on this page matches your search.</span></div></div>");
        return b.toString();
    }

    // =====================================================================
    //  INTERVIEWS
    // =====================================================================

    public static String interviewsBody(List<Interview> list, List<Application> applications) {
        StringBuilder b = new StringBuilder();
        b.append(pageHead("Interviews", "Schedule rounds and keep track of upcoming interviews.", ""));
        b.append("<div class=\"card\"><div class=\"card-head\"><div><h2>Schedule an interview</h2>")
         .append("<p class=\"sub\">Pick an application, the round and the date.</p></div></div>")
         .append("<form class=\"inline-form iv\" method=\"post\" action=\"/interviews/add\">")
         .append("<div class=\"field\"><label for=\"i-app\">Application</label><select id=\"i-app\" name=\"application_id\" required><option value=\"\">Select application</option>");
        for (Application a : applications) {
            b.append(opt(String.valueOf(a.id()), a.studentName() + " - " + a.companyName() + " [" + a.status() + "]", false));
        }
        b.append("</select></div><div class=\"field\"><label for=\"i-round\">Round</label><select id=\"i-round\" name=\"round\">");
        for (String r : List.of("Aptitude", "Technical", "HR", "Group Discussion")) {
            b.append(opt(r, r, false));
        }
        b.append("</select></div><div class=\"field\"><label for=\"i-date\">Date</label><input id=\"i-date\" type=\"date\" name=\"interview_date\" required></div>")
         .append("<div class=\"field\"><label for=\"i-rem\">Remarks</label><input id=\"i-rem\" name=\"remarks\" placeholder=\"Optional\" maxlength=\"255\"></div>")
         .append("<button class=\"btn btn-primary\" type=\"submit\">Schedule</button></form></div>");

        b.append("<div class=\"card table-card\"><div class=\"toolbar\"><div class=\"search\">").append(icon(IC_SEARCH))
         .append("<input type=\"search\" placeholder=\"Search interviews\" data-filter=\"t-interviews\" autocomplete=\"off\" aria-label=\"Search interviews\"></div>")
         .append("<span class=\"count\">").append(list.size()).append(list.size() == 1 ? " interview" : " interviews").append("</span></div>");
        if (list.isEmpty()) {
            b.append(emptyState(IC_CAL, "No interviews scheduled", "Use the form above to schedule the first interview.", null));
            return b.append("</div>").toString();
        }
        b.append("<div class=\"table-wrap\"><table class=\"tbl\" id=\"t-interviews\"><thead><tr><th>Date</th><th>Student</th><th>Company</th>")
         .append("<th>Round</th><th>Remarks</th><th class=\"r\"></th></tr></thead><tbody>");
        for (Interview i : list) {
            b.append("<tr><td class=\"nowrap\"><b>").append(esc(i.date())).append("</b> <span data-date=\"").append(esc(i.date()))
             .append("\"></span></td><td><div class=\"cell-user\">").append(avatar(i.studentName())).append("<div><b>")
             .append(esc(i.studentName())).append("</b></div></div></td><td>").append(esc(i.companyName()))
             .append("</td><td><span class=\"pill\">").append(esc(i.round())).append("</span></td><td class=\"mute\">")
             .append(esc(i.remarks())).append("</td><td><div class=\"row-actions\">")
             .append(deleteForm("/interviews/delete", i.id(), "Delete this interview?")).append("</div></td></tr>");
        }
        b.append("</tbody></table></div><div class=\"empty-state\" id=\"t-interviews-empty\" hidden><b>No matching interviews</b>")
         .append("<span>Nothing on this page matches your search.</span></div></div>");
        return b.toString();
    }

    // =====================================================================
    //  REPORTS
    // =====================================================================

    public static String reportsBody(Summary s, List<CompanyStat> companies, List<BranchStat> branches,
                                     List<Placement> placements, List<Student> notApplied) {
        int placedPct = pctInt(s.placed(), s.students());
        StringBuilder b = new StringBuilder();
        b.append(pageHead("Reports", "Placement outcomes by company, branch and student.",
                "<button class=\"btn\" type=\"button\" onclick=\"window.print()\">" + icon(IC_PRINT) + "Print report</button>"));

        b.append("<div class=\"grid g4\">")
         .append(stat("t-indigo", IC_USERS, s.students(), "Total students", null, ""))
         .append(stat("t-green", IC_AWARD, s.placed(), "Placed", null, ""))
         .append(stat("t-amber", IC_CLOCK, s.students() - s.placed(), "Not placed yet", null, ""))
         .append(stat("t-blue", IC_TARGET, pct(s.placed(), s.students()), "Placement %", null, ""))
         .append("</div>");

        // donut + company chart
        int max = 1;
        for (CompanyStat c : companies) {
            max = Math.max(max, c.applicants());
        }
        b.append("<div class=\"grid g-4-6\"><div class=\"card\"><div class=\"card-head\"><div><h2>Overall placement</h2>")
         .append("<p class=\"sub\">Placed vs yet to be placed</p></div></div><div class=\"donut-wrap\">")
         .append(donut(placedPct, pct(s.placed(), s.students()), "placed"))
         .append("<div class=\"legend\"><div><i style=\"background:#4f46e5\"></i>Placed<b>").append(s.placed()).append("</b></div>")
         .append("<div><i style=\"background:#e8ebf5\"></i>Not placed<b>").append(Math.max(0, s.students() - s.placed()))
         .append("</b></div></div></div></div>");

        b.append("<div class=\"card\"><div class=\"card-head\"><div><h2>Company-wise results</h2>")
         .append("<p class=\"sub\">Applicants and selections per company</p></div></div>")
         .append("<div class=\"chart-legend\"><span><i style=\"background:#c7d2fe\"></i>Applicants</span>")
         .append("<span><i style=\"background:#16a34a\"></i>Selected</span></div>");
        if (companies.isEmpty()) {
            b.append("<p class=\"mute\">No companies yet.</p>");
        }
        for (CompanyStat c : companies) {
            b.append("<div class=\"hbar\"><div class=\"hbar-top\"><span>").append(esc(c.company())).append("</span><em>")
             .append(c.selected()).append(" selected / ").append(c.applicants()).append(" applicants</em></div>")
             .append("<div class=\"track\"><i class=\"f1\" style=\"width:").append(pctInt(c.applicants(), max)).append("%\"></i>")
             .append("<i class=\"fg\" style=\"width:").append(pctInt(c.selected(), max)).append("%\"></i></div></div>");
        }
        b.append("</div></div>");

        // branch chart + table
        b.append("<div class=\"card\"><div class=\"card-head\"><div><h2>Branch-wise placement</h2>")
         .append("<p class=\"sub\">Share of students placed in each branch</p></div></div>");
        if (branches.isEmpty()) {
            b.append("<p class=\"mute\">No students yet.</p>");
        } else {
            b.append("<div class=\"cols\">");
            for (BranchStat br : branches) {
                int h = pctInt(br.placed(), br.total());
                b.append("<div class=\"col\"><span class=\"val\">").append(pct(br.placed(), br.total())).append("</span>")
                 .append("<div class=\"bar\" style=\"height:").append(Math.max(h, 2)).append("%\"></div></div>");
            }
            b.append("</div><div class=\"col-labels\">");
            for (BranchStat br : branches) {
                b.append("<span>").append(esc(br.branch())).append("</span>");
            }
            b.append("</div>");
        }
        b.append("</div>");

        b.append("<div class=\"card table-card\"><div class=\"toolbar\"><b>Branch summary</b></div><div class=\"table-wrap\">")
         .append("<table class=\"tbl\"><thead><tr><th>Branch</th><th>Students</th><th>Placed</th><th>Placement %</th></tr></thead><tbody>");
        for (BranchStat br : branches) {
            b.append("<tr><td><span class=\"pill\">").append(esc(br.branch())).append("</span></td><td>").append(br.total())
             .append("</td><td>").append(br.placed()).append("</td><td class=\"nowrap\">").append(pct(br.placed(), br.total()))
             .append("<span class=\"meter\"><i style=\"width:").append(pctInt(br.placed(), br.total())).append("%\"></i></span></td></tr>");
        }
        b.append("</tbody></table></div></div>");

        // placements
        b.append("<div class=\"card table-card\"><div class=\"toolbar\"><b>Selected students</b>")
         .append("<span class=\"count\">Highest package first</span></div>");
        if (placements.isEmpty()) {
            b.append(emptyState(IC_AWARD, "Nobody selected yet", "Selected students will appear here once applications are marked Selected.", null));
        } else {
            b.append("<div class=\"table-wrap\"><table class=\"tbl\"><thead><tr><th>Student</th><th>Branch</th><th>Company</th><th>Role</th>")
             .append("<th>Package</th></tr></thead><tbody>");
            for (Placement p : placements) {
                b.append("<tr><td><div class=\"cell-user\">").append(avatar(p.student())).append("<div><b>").append(esc(p.student()))
                 .append("</b></div></div></td><td><span class=\"pill\">").append(esc(p.branch())).append("</span></td><td>")
                 .append(esc(p.company())).append("</td><td>").append(esc(p.role())).append("</td><td><span class=\"pill pkg\">")
                 .append(num(p.packageLpa())).append(" LPA</span></td></tr>");
            }
            b.append("</tbody></table></div>");
        }
        b.append("</div>");

        // not applied
        b.append("<div class=\"card table-card\"><div class=\"toolbar\"><b>Students who have not applied anywhere</b></div>");
        if (notApplied.isEmpty()) {
            b.append(emptyState(IC_CHECK, "Everyone has applied", "Every student has applied to at least one company.", null));
        } else {
            b.append("<div class=\"table-wrap\"><table class=\"tbl\"><thead><tr><th>Student</th><th>Branch</th><th>CGPA</th></tr></thead><tbody>");
            for (Student st : notApplied) {
                b.append("<tr><td><div class=\"cell-user\">").append(avatar(st.name())).append("<div><b>").append(esc(st.name()))
                 .append("</b><small>").append(esc(st.email())).append("</small></div></div></td><td><span class=\"pill\">")
                 .append(esc(st.branch())).append("</span></td><td>").append(cgpaPill(st.cgpa())).append("</td></tr>");
            }
            b.append("</tbody></table></div>");
        }
        b.append("</div>");
        return b.toString();
    }
}
