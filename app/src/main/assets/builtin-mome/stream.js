var F=[{"id": "bbb", "title": "Big Buck Bunny", "url": "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8", "about": "Blender Foundation open movie (CC BY 3.0), peach.blender.org"}, {"id": "tos", "title": "Tears of Steel", "url": "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8", "about": "(CC BY 3.0) Blender Foundation, mango.blender.org"}];
function find(l){return F.find(f=>f.id===l)}
exports.getStream=async({link})=>[{server:'Official test stream',link:find(link).url,type:'m3u8'}];
