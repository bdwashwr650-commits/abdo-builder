var n = 0;
var out = document.getElementById('out');
document.getElementById('btn').onclick = function () {
  n = n + 1;
  out.textContent = n;
  console.log('العدد بقى', n);
};