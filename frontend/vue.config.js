const { defineConfig } = require('@vue/cli-service');
const path = require('path');
const MiniCssExtractPlugin = require('mini-css-extract-plugin');


module.exports = defineConfig({
  transpileDependencies: true,
  outputDir: 'dist',
  chainWebpack: config => {
    config
      .plugin('extract-css')
      .use(MiniCssExtractPlugin, [
        {
          filename: 'css/[name].css',
          chunkFilename: 'css/[name].css',
        },
      ])
      .tap(args => {
        args[0].filename = 'css/[name].css';
        args[0].chunkFilename = 'css/[name].css';
        return args;
      });
      
      config.resolve.alias
      .set('@', path.resolve(__dirname, 'src/'))
  },
  configureWebpack: {
    output: {
      filename: 'js/[name].js',
      chunkFilename: 'assets/js/[name].js'
    },
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src')
      }
    },
    module: {
      rules: [
        {
          test: /\.css$/,
          use: [
            'sass-loader',
          ]
        }
      ],
    },
    devtool: 'source-map'
  },
  css: {
    loaderOptions: {
      sass: {
        additionalData: `
          @import "@/assets/styles/_common/_variables.scss";
        `
      }
    }
  },
  devServer: {
    // 필요 시 API 서버 프록시 설정
    // proxy: {
    //   "/": {
    //     target: "http://localhost:8080",
    //     changeOrigin: true,
    //     ws: false
    //   }
    // }
  }
})
