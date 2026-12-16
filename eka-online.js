import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import { getAuth, GoogleAuthProvider, signInWithPopup, signOut, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import { getFirestore, collection, addDoc, getDocs, query, orderBy, limit, serverTimestamp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";
import { getDatabase, ref, set, onValue, push, onDisconnect, serverTimestamp as rtdbTimestamp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-database.js";
import { firebaseConfig } from "./firebase-config.js";

const ready = firebaseConfig.apiKey !== "ISI_API_KEY" && firebaseConfig.projectId !== "ISI_PROJECT";
const style = document.createElement("style");
style.textContent = `
#eka-online{position:absolute;right:10px;top:52px;z-index:5;width:min(310px,calc(100% - 20px));max-height:65%;overflow:auto;background:#142238f2;border:1px solid #60738e;border-radius:12px;padding:10px;box-shadow:0 8px 28px #0008;font:13px system-ui;color:#fff}
#eka-online button,#eka-online input{font:inherit;border-radius:7px;border:1px solid #60738e;padding:7px;background:#253852;color:#fff}
#eka-online button{cursor:pointer}#eka-online .line{display:flex;gap:6px;margin:6px 0}#eka-online input{min-width:0;flex:1}#eka-online .wide{width:100%}#eka-online .feed{height:105px;overflow:auto;background:#0b1728;border-radius:7px;padding:7px;margin:6px 0;overflow-wrap:anywhere}#eka-online .muted{color:#aabbd1;font-size:11px}#eka-online h3{color:#ffd166;margin:2px 0 7px;font-size:15px}
`;
document.head.append(style);
const panel=document.createElement("aside");
panel.id="eka-online";
panel.innerHTML=`<h3>🌐 EKA ONLINE</h3><div id="eka-status" class="muted">Mode demo lokal</div><div class="line"><button id="eka-login" class="wide">Masuk dengan Google</button><button id="eka-logout" hidden>Keluar</button></div><div id="eka-user" class="muted">Konfigurasikan Firebase untuk mengaktifkan multiplayer.</div><hr><h3>🌍 Dunia EKA</h3><div class="line"><input id="eka-world-name" maxlength="24" placeholder="Nama dunia baru"><button id="eka-create-world">Buat</button></div><div id="eka-world-list" class="feed">Daftar dunia muncul setelah login.</div><hr><h3>💬 Chat dunia</h3><div id="eka-chat-feed" class="feed">Chat online tersedia setelah Firebase aktif.</div><div class="line"><input id="eka-chat-text" maxlength="240" placeholder="Tulis pesan..."><button id="eka-send">Kirim</button></div><p class="muted">EKA Presence & chat realtime. Trading aman dan farming server akan diaktifkan setelah skema inventaris ditetapkan.</p>`;
document.querySelector(".stage").append(panel);
const $=id=>document.getElementById(id);
let app,auth,db,rtdb,user,currentWorld="eka-world-01",stopChat=null,stopPresence=null;
function status(t){$("eka-status").textContent=t}
if(!ready){$("eka-login").disabled=true;$("eka-create-world").disabled=true;$("eka-send").disabled=true;status("Firebase belum dikonfigurasi — game lokal tetap bisa dimainkan.");}
else {
  app=initializeApp(firebaseConfig);auth=getAuth(app);db=getFirestore(app);rtdb=getDatabase(app);
  $("eka-login").onclick=async()=>{try{await signInWithPopup(auth,new GoogleAuthProvider())}catch(e){status("Login gagal: "+e.message)}};
  $("eka-logout").onclick=()=>signOut(auth);
  onAuthStateChanged(auth,async u=>{
    user=u;$("eka-login").hidden=!!u;$("eka-logout").hidden=!u;
    $("eka-user").textContent=u?(u.displayName||"Pemain EKA"):"Silakan login untuk masuk dunia online.";
    status(u?"Terhubung sebagai "+(u.displayName||"Pemain EKA"):"Belum login");
    if(stopChat){stopChat();stopChat=null} if(stopPresence){stopPresence();stopPresence=null}
    if(!u)return;
    const presenceRef=ref(rtdb,"ekaPresence/"+currentWorld+"/"+u.uid);
    await set(presenceRef,{name:u.displayName||"Pemain EKA",x:0,y:0,updatedAt:rtdbTimestamp()});
    onDisconnect(presenceRef).remove();
    const chatRef=ref(rtdb,"ekaChat/"+currentWorld);
    stopChat=onValue(chatRef,snap=>{
      const rows=Object.values(snap.val()||{}).slice(-40);
      $("eka-chat-feed").innerHTML=rows.map(m=>"<div><b>"+escapeHtml(m.name||"Pemain")+"</b>: "+escapeHtml(m.text||"")+"</div>").join("")||"Belum ada pesan.";
      $("eka-chat-feed").scrollTop=$("eka-chat-feed").scrollHeight;
    });
    await loadWorlds();
  });
  $("eka-send").onclick=async()=>{
    const text=$("eka-chat-text").value.trim();if(!user||!text)return;
    try{await push(ref(rtdb,"ekaChat/"+currentWorld),{uid:user.uid,name:user.displayName||"Pemain EKA",text,createdAt:rtdbTimestamp()});$("eka-chat-text").value=""}
    catch(e){status("Chat gagal: "+e.message)}
  };
  $("eka-chat-text").addEventListener("keydown",e=>{if(e.key==="Enter")$("eka-send").click()});
  $("eka-create-world").onclick=async()=>{
    if(!user)return status("Login dahulu.");
    const name=$("eka-world-name").value.trim().toLowerCase().replace(/[^a-z0-9_-]/g,"-").slice(0,24);
    if(!name)return status("Nama dunia EKA wajib diisi.");
    try{const doc=await addDoc(collection(db,"ekaWorlds"),{name,ownerUid:user.uid,createdAt:serverTimestamp(),width:100,height:35,description:"Dunia EKA"});currentWorld=doc.id;status("Dunia dibuat: "+name);await loadWorlds()}
    catch(e){status("Gagal membuat dunia: "+e.message)}
  };
}
async function loadWorlds(){
  try{const snap=await getDocs(query(collection(db,"ekaWorlds"),orderBy("createdAt","desc"),limit(30)));$("eka-world-list").innerHTML="";
    snap.forEach(d=>{const w=d.data(),b=document.createElement("button");b.className="wide";b.textContent="🌍 "+w.name+" — "+(w.ownerUid===user.uid?"Dunia saya":"Kunjungi");b.onclick=()=>{currentWorld=d.id;status("Dunia aktif: "+w.name);if(stopChat)stopChat();stopChat=onValue(ref(rtdb,"ekaChat/"+currentWorld),s=>{$("eka-chat-feed").innerHTML=Object.values(s.val()||{}).slice(-40).map(m=>"<div><b>"+escapeHtml(m.name||"Pemain")+"</b>: "+escapeHtml(m.text||"")+"</div>").join("")})};$("eka-world-list").append(b)});
    if(!snap.size)$("eka-world-list").textContent="Belum ada dunia. Buat dunia pertama!";
  }catch(e){$("eka-world-list").textContent="Tidak dapat memuat dunia: "+e.message}
}
function escapeHtml(v){return String(v).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]))}
