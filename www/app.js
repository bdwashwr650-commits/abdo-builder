var secret = Math.floor(Math.random() * 100) + 1;
var left = 7;
var msg = document.getElementById('msg');

document.getElementById('try').onclick = function () {
  var g = parseInt(document.getElementById('guess').value, 10);
  if (isNaN(g)) { msg.textContent = 'اكتب رقم'; return; }
  left = left - 1;
  if (g === secret) {
    msg.textContent = 'صح! الرقم كان ' + secret;
    return;
  }
  if (left <= 0) {
    msg.textContent = 'خلصت المحاولات. الرقم كان ' + secret;
    return;
  }
  msg.textContent = (g < secret ? 'أكبر من كده' : 'أصغر من كده') + ' — فاضل ' + left + ' محاولات';
};