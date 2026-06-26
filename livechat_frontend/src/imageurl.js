// const imgRoot = "https://frontend.ghjk68.com/images"
// export default imgRoot ;

let imgRoot;

if (window.location.host === 'www.hualong.xyz') {
  imgRoot = 'https://www.hualong.xyz/images';
} else if (window.location.host === 'newakfrontend.loanbackend.xyz') {
  imgRoot = 'https://newakfrontend.loanbackend.xyz/images';
} else if (window.location.host === 'www.hl008.me') {
  imgRoot = 'https://www.hl008.me/images';
} else if (window.location.host === 'www.hl666666.xyz') {
  imgRoot = 'https://www.hl666666.xyz/images';
} else if (window.location.host === 'www.hl8888.vip') {
  imgRoot = 'https://www.hl8888.vip/images';
} else {
  imgRoot = 'https://www.hualong.xyz/images';
}
// const imgRoot = "http://localhost:3000/"
export default imgRoot;
