import axios from 'axios';

// 1) Let Axios send credentials (cookies) for every request
axios.defaults.withCredentials = true;

// 2) If Spring sets a cookie named 'XSRF-TOKEN', read it and
//    send it back in the 'X-XSRF-TOKEN' header automatically
axios.defaults.xsrfCookieName = 'XSRF-TOKEN';
axios.defaults.xsrfHeaderName = 'X-XSRF-TOKEN';

// That's it. Just import this config *once* in your app
export default axios;
