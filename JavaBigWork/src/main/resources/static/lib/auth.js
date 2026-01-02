
(function() {


    if (typeof axios !== 'undefined') {
        // 添加请求拦截器
        axios.interceptors.request.use(function (config) {
            var currentRole = sessionStorage.getItem('currentRole');

            if (currentRole) {
                // 在请求头里带上标记
                config.headers['X-Role-Type'] = currentRole;
            }
            return config;
        }, function (error) {
            return Promise.reject(error);
        });
    } else {
        console.error("Axios not found! Make sure axios.js is loaded before auth.js");
    }
})();