// Generated from the pinned Streamlink 8.6.3 plugins documentation for the UI demo.
// Source: https://streamlink.github.io/plugins.html (132 built-in plugins)
window.TUKI_DEMO_DATA = {
  "generatedFrom": "Streamlink 8.6.3 plugins documentation (https://streamlink.github.io/plugins.html)",
  "streamlinkVersion": "8.6.3",
  "presets": [
    {
      "key": "twitch",
      "name": "Twitch",
      "urlTemplate": "https://www.twitch.tv/{identifier}",
      "placeholder": "Enter channel name (e.g. ninja)",
      "sample": "ninja"
    },
    {
      "key": "youtube",
      "name": "YouTube",
      "urlTemplate": "https://www.youtube.com/{identifier}",
      "placeholder": "Enter @username, channel ID, or video path",
      "sample": "@tukiwatch"
    },
    {
      "key": "youtu-be",
      "name": "YouTube (youtu.be)",
      "urlTemplate": "https://youtu.be/{identifier}",
      "placeholder": "Enter video ID",
      "sample": "dQw4w9WgXcQ"
    },
    {
      "key": "tiktok",
      "name": "TikTok",
      "urlTemplate": "https://www.tiktok.com/@{identifier}",
      "placeholder": "Enter @username or stream URL",
      "sample": "tukiwatch"
    },
    {
      "key": "kick",
      "name": "Kick",
      "urlTemplate": "https://kick.com/{identifier}",
      "placeholder": "Enter channel name",
      "sample": "xqc"
    },
    {
      "key": "facebook",
      "name": "Facebook",
      "urlTemplate": "https://www.facebook.com/{identifier}",
      "placeholder": "Enter page name or video URL",
      "sample": "tukiwatch"
    },
    {
      "key": "instagram",
      "name": "Instagram",
      "urlTemplate": "https://www.instagram.com/{identifier}",
      "placeholder": "Enter username or post path",
      "sample": "tukiwatch"
    },
    {
      "key": "bigo",
      "name": "Bigo Live",
      "urlTemplate": "https://www.bigo.tv/{identifier}",
      "placeholder": "Enter streamer name",
      "sample": "tukiwatch"
    },
    {
      "key": "dailymotion",
      "name": "Dailymotion",
      "urlTemplate": "https://www.dailymotion.com/{identifier}",
      "placeholder": "Enter video or user path",
      "sample": "video/x8demo"
    },
    {
      "key": "vimeo",
      "name": "Vimeo",
      "urlTemplate": "https://vimeo.com/{identifier}",
      "placeholder": "Enter video ID or user path",
      "sample": "76979871"
    },
    {
      "key": "steam",
      "name": "Steam Community",
      "urlTemplate": "https://steamcommunity.com/{identifier}",
      "placeholder": "Enter broadcast path",
      "sample": "broadcast/demo"
    },
    {
      "key": "bilibili",
      "name": "Bilibili",
      "urlTemplate": "https://live.bilibili.com/{identifier}",
      "placeholder": "Enter channel ID or video path",
      "sample": "6"
    },
    {
      "key": "huya",
      "name": "Huya",
      "urlTemplate": "https://www.huya.com/{identifier}",
      "placeholder": "Enter streamer name",
      "sample": "tukiwatch"
    },
    {
      "key": "picarto",
      "name": "Picarto",
      "urlTemplate": "https://picarto.tv/{identifier}",
      "placeholder": "Enter channel name",
      "sample": "tukiwatch"
    },
    {
      "key": "trovo",
      "name": "Trovo",
      "urlTemplate": "https://trovo.live/{identifier}",
      "placeholder": "Enter channel name",
      "sample": "tukiwatch"
    },
    {
      "key": "vk",
      "name": "VK",
      "urlTemplate": "https://vk.com/{identifier}",
      "placeholder": "Enter video or user path",
      "sample": "video-1_456"
    },
    {
      "key": "dlive",
      "name": "DLive",
      "urlTemplate": "https://dlive.tv/{identifier}",
      "placeholder": "Enter channel name",
      "sample": "tukiwatch"
    },
    {
      "key": "goodgame",
      "name": "GoodGame",
      "urlTemplate": "https://goodgame.ru/{identifier}",
      "placeholder": "Enter channel name",
      "sample": "tukiwatch"
    },
    {
      "key": "abematv",
      "name": "AbemaTV",
      "urlTemplate": "https://abema.tv/{identifier}",
      "placeholder": "Enter channel or program path",
      "sample": "channels"
    },
    {
      "key": "aloula",
      "name": "Aloula",
      "urlTemplate": "https://www.aloula.sa/{identifier}",
      "placeholder": "Enter channel or video path",
      "sample": "live"
    },
    {
      "key": "custom",
      "name": "Custom URL",
      "urlTemplate": "{identifier}",
      "placeholder": "https://example.com/live/stream.m3u8",
      "sample": "https://example.com/live/stream.m3u8"
    }
  ],
  "accentByPreset": {
    "twitch": "#9146FF",
    "youtube": "#FF0000",
    "youtu-be": "#FF0000",
    "kick": "#53FC18",
    "tiktok": "#EE1D52",
    "facebook": "#1877F2",
    "instagram": "#E4405F",
    "bigo": "#FF6B35",
    "dailymotion": "#0066DC",
    "vimeo": "#1AB7EA",
    "steam": "#4B6A8F",
    "bilibili": "#FB7299",
    "huya": "#FF7F00",
    "picarto": "#1DA1F2",
    "trovo": "#00D7FF",
    "vk": "#4680C2",
    "dlive": "#FFD700",
    "goodgame": "#00AA00",
    "abematv": "#00D4AA",
    "aloula": "#FF6B6B"
  },
  "plugins": [
    {
      "id": "abematv",
      "description": "Japanese live TV streaming website with multiple channels including news, sports, entertainment and anime.",
      "urls": [
        "abema.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Japan",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "AbemaTV",
      "curatedPreset": "abematv",
      "accent": "#00D4AA",
      "v": 1
    },
    {
      "id": "adultswim",
      "description": "American live TV channel and video on-demand service owned by Warner Bros.",
      "urls": [
        "adultswim.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "various",
      "account": null,
      "browser": null,
      "notes": [
        "VODs may be protected by DRM"
      ],
      "arguments": [],
      "metadata": [],
      "name": "Adult Swim",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "albavision",
      "description": "TV network with multiple live TV channels broadcasting across various Latin American countries.",
      "urls": [
        "antena7.com.do",
        "atv.pe",
        "c9n.com.py",
        "canal10.com.ni",
        "canal12.com.sv",
        "chapintv.com",
        "elnueve.com.ar",
        "redbolivision.tv.bo",
        "repretel.com",
        "rts.com.ec",
        "snt.com.py",
        "tvc.com.ec",
        "vtv.com.hn"
      ],
      "types": [
        "live"
      ],
      "region": "various",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Albavision",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "aloula",
      "description": "Live TV channels and video on-demand service from the SBA, a Saudi, state-owned broadcaster.",
      "urls": [
        "aloula.sba.sa",
        "aloula.sa"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "Aloula",
      "curatedPreset": "aloula",
      "accent": "#FF6B6B",
      "v": 1
    },
    {
      "id": "app17",
      "description": "Social platform delivering live broadcasts on diverse topics, from politics and music to entertainment.",
      "urls": [
        "17app.co"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "App17",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "ard_mediathek",
      "description": "Live TV channels and video on-demand service from ARD, a German public, independent broadcaster.",
      "urls": [
        "ardmediathek.de",
        "mediathek.daserste.de"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Germany",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "ARD Mediathek",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "artetv",
      "description": "European public service channel promoting culture, including magazine shows, concerts and documentaries.",
      "urls": [
        "arte.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "ARTE TV",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "atpchallenger",
      "description": "Tennis tournaments organized by the Association of Tennis Professionals.",
      "urls": [
        "atptour.com/en/atp-challenger-tour/challenger-tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "ATP Challenger",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "atresplayer",
      "description": "Spanish live TV channels from Atresmedia Television, including Antena 3 and laSexta.",
      "urls": [
        "atresplayer.com"
      ],
      "types": [
        "live"
      ],
      "region": "Spain",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Atresplayer",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "bbciplayer",
      "description": "Live TV channels and video on-demand service from the BBC, a British public, state-owned broadcaster.",
      "urls": [
        "bbc.co.uk/iplayer"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "United Kingdom",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--bbciplayer-username",
        "--bbciplayer-password",
        "--bbciplayer-hd"
      ],
      "metadata": [],
      "name": "BBC iPlayer",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "bfmtv",
      "description": "French live TV channels, live streams and video content, owned by NextRadioTV.",
      "urls": [
        "bfmtv.com",
        "01net.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "BFM TV",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "bigo",
      "description": "Global live-streaming platform for live video game broadcasts and individual live streams.",
      "urls": [
        "bigo.tv"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "Bigo Live",
      "curatedPreset": "bigo",
      "accent": "#FF6B35",
      "v": 1
    },
    {
      "id": "bilibili",
      "description": "Chinese video sharing website based in Shanghai, themed around animation, comics, and games (ACG).",
      "urls": [
        "live.bilibili.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Bilibili",
      "curatedPreset": "bilibili",
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "blasttv",
      "description": "Esports tournaments run by BlastTV, based in Denmark.",
      "urls": [
        "blast.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "BlastTV",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "blazetv",
      "description": "British live TV channel and video on-demand service from Blaze, owned by A&E Networks UK.",
      "urls": [
        "blaze.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "United Kingdom",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "Blaze TV",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "bloomberg",
      "description": "America-based television network centred towards business and capital market programming.",
      "urls": [
        "bloomberg.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "Bloomberg",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "brightcove",
      "description": "Global live-streaming and video on-demand hosting platform.",
      "urls": [
        "players.brightcove.net"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "Brightcove",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "btv",
      "description": "A privately owned Bulgarian live TV channel.",
      "urls": [
        "btvplus.bg"
      ],
      "types": [
        "live"
      ],
      "region": "Bulgaria",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "BTV",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "cbsnews",
      "description": "24-hour live-streaming world news channel, based in the United States of America.",
      "urls": [
        "cbsnews.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "CBS News",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "cdnbg",
      "description": "Bulgarian CDN hosting live content for various websites in Bulgaria.",
      "urls": [
        "armymedia.bg",
        "bgonair.bg",
        "bloombergtv.bg",
        "bnt.bg",
        "i.cdn.bg",
        "nova.bg",
        "mu-vi.tv"
      ],
      "types": [
        "live"
      ],
      "region": "Bulgaria",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "CDN.bg",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "ceskatelevize",
      "description": "Live TV channels from CT, a Czech public, state-owned broadcaster.",
      "urls": [
        "ceskatelevize.cz"
      ],
      "types": [
        "live"
      ],
      "region": "Czechia",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "Česká televize",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "chzzk",
      "description": "South Korean live-streaming platform for gaming, entertainment, and other creative content. Owned by Naver.",
      "urls": [
        "chzzk.naver.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "CHZZK",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "cinergroup",
      "description": "Turkish live TV channels from Ciner Group, including Haberturk TV and Show TV.",
      "urls": [
        "bloomberght.com",
        "haberturk.com",
        "haberturk.tv",
        "showmax.com.tr",
        "showturk.com.tr",
        "showtv.com.tr"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Cinergroup",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "clubbingtv",
      "description": "Television channel dedicated to electronic music, DJs and dance music culture.",
      "urls": [
        "clubbingtv.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": "Login required",
      "browser": null,
      "notes": [],
      "arguments": [
        "--clubbingtv-username",
        "--clubbingtv-password"
      ],
      "metadata": [],
      "name": "Clubbing TV",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "cmmedia",
      "description": "Live TV channel and video on-demand service from CMM, a Spanish public, state-owned broadcaster.",
      "urls": [
        "cmmedia.es"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [
        "Content not licensed for digital distribution is unavailable via the live channel stream."
      ],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "CM Media",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "cnbce",
      "description": "Turkish live TV channel owned by NBCUniversal Media.",
      "urls": [
        "cnbce.com"
      ],
      "types": [
        "live"
      ],
      "region": "Turkey",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "CNBC-e",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "cnews",
      "description": "French free-to-air news channel, providing 24-hour national and global news coverage.",
      "urls": [
        "cnews.fr"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "CNews",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "dailymotion",
      "description": "Global live-streaming and video on-demand hosting platform.",
      "urls": [
        "dailymotion.com",
        "lequipe.fr"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "Dailymotion",
      "curatedPreset": "dailymotion",
      "accent": "#0066DC",
      "v": 1
    },
    {
      "id": "delfi",
      "description": "Internet portal in Estonia, Latvia, and Lithuania providing daily news, ranging from gardening to politics.",
      "urls": [
        "delfi.lt",
        "delfi.ee",
        "delfi.lv"
      ],
      "types": [
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Delfi",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "deutschewelle",
      "description": "Live TV channels and video on-demand service from Deutsche Welle, a German public, state-owned broadcaster.",
      "urls": [
        "dw.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "Deutsche Welle",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "dlive",
      "description": "Global live-streaming platform owned by BitTorrent, Inc.",
      "urls": [
        "dlive.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "DLive",
      "curatedPreset": "dlive",
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "dogan",
      "description": "Turkish live TV channels and video on-demand service from Dogan Group, including CNN Turk and Kanal D.",
      "urls": [
        "cnnturk.com",
        "dreamturk.com.tr",
        "dreamtv.com.tr",
        "kanald.com.tr"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Doğan",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "dogus",
      "description": "Turkish live TV channels from Dogus Group, including Euro Star, Star and NTV.",
      "urls": [
        "eurostartv.com.tr",
        "kralmuzik.com.tr",
        "ntv.com.tr",
        "startv.com.tr"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Doğuş",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "douyin",
      "description": "Chinese live-streaming platform owned by ByteDance.",
      "urls": [
        "live.douyin.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "Douyin",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "douyu",
      "description": "Chinese live-streaming platform for live video game broadcasts, operated by Douyu Technology.",
      "urls": [
        "www.douyu.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "Douyu",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "drdk",
      "description": "Live TV channels from DR, a Danish public, state-owned broadcaster.",
      "urls": [
        "dr.dk"
      ],
      "types": [
        "live"
      ],
      "region": "Denmark",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "DR DK",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "earthcam",
      "description": "A network of live webcams for tourism and entertainment.",
      "urls": [
        "earthcam.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [
        "Only works for the cams hosted on EarthCam"
      ],
      "arguments": [],
      "metadata": [
        "author",
        "category",
        "title"
      ],
      "name": "EarthCam",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "euronews",
      "description": "French television news network, covering world news from the European perspective.",
      "urls": [
        "euronews.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [
        "Euronews ignores the HTTP client's data decompression capabilities.",
        "Streamlink's optional brotli dependency is therefore strictly required."
      ],
      "arguments": [],
      "metadata": [],
      "name": "Euronews",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "facebook",
      "description": "Global live-streaming and video hosting social platform owned by Meta Platforms, Inc.",
      "urls": [
        "facebook.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "Facebook",
      "curatedPreset": "facebook",
      "accent": "#1877F2",
      "v": 1
    },
    {
      "id": "filmon",
      "description": "Live local TV channels and video on-demand service. OTT service from FilmOn.",
      "urls": [
        "filmon.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "author",
        "category"
      ],
      "name": "FilmOn",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "goltelevision",
      "description": "Spanish live TV sports channel owned by Gol Network.",
      "urls": [
        "goltelevision.com"
      ],
      "types": [
        "live"
      ],
      "region": "Spain",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Gol Television",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "goodgame",
      "description": "Russian live-streaming platform for live video game broadcasts.",
      "urls": [
        "goodgame.ru"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "GoodGame",
      "curatedPreset": "goodgame",
      "accent": "#00AA00",
      "v": 1
    },
    {
      "id": "googledrive",
      "description": "Stream videos stored in Google Drive.",
      "urls": [
        "docs.google.com",
        "drive.google.com"
      ],
      "types": [
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Google Drive",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "gulli",
      "description": "French live TV channel and video on-demand service owned by Gulli.",
      "urls": [
        "replay.gulli.fr"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "France",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Gulli",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "hiplayer",
      "description": "United Arab Emirates CDN hosting live content for various websites in The Middle East.",
      "urls": [
        "alwasat.ly"
      ],
      "types": [
        "live"
      ],
      "region": "various",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "HiPlayer",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "htv",
      "description": "Vietnamese live TV channels owned by the People's Committee of Ho Chi Minh City.",
      "urls": [
        "htv.com.vn"
      ],
      "types": [
        "live"
      ],
      "region": "Vietnam",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "HTV",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "huajiao",
      "description": "Chinese live-streaming platform for live video game broadcasts and individual live streams.",
      "urls": [
        "huajiao.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "author",
        "category",
        "title"
      ],
      "name": "Huajiao",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "huya",
      "description": "Chinese live-streaming platform for live video game broadcasts and individual live streams.",
      "urls": [
        "huya.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "Huya",
      "curatedPreset": "huya",
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "invintus",
      "description": "Global live streaming and video on-demand hosting platform.",
      "urls": [
        "player.invintus.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Invintus",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "kick",
      "description": "Global live-streaming and video hosting social platform owned by Kick Streaming Pty Ltd.",
      "urls": [
        "kick.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": "Required for solving a JS challenge that allows access to the Kick API",
      "notes": [],
      "arguments": [
        "--kick-low-latency"
      ],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "Kick",
      "curatedPreset": "kick",
      "accent": "#53FC18",
      "v": 1
    },
    {
      "id": "kugou",
      "description": "Artist and fan live streaming for live video game broadcasts and individual live streams.",
      "urls": [
        "fanxing.kugou.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Kugou",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "livestream",
      "description": "Global live-streaming and video on-demand hosting platform.",
      "urls": [
        "livestream.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "Livestream",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "lnk",
      "description": "Lithuanian live TV channels from LNK Group, including 2TV, BTV, Info TV, LNK and TV1.",
      "urls": [
        "lnk.lt"
      ],
      "types": [
        "live"
      ],
      "region": "Lithuania",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "LNK",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "lrt",
      "description": "Live TV channels from LRT, a Lithuanian public, state-owned broadcaster.",
      "urls": [
        "lrt.lt"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "LRT",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "ltv_lsm_lv",
      "description": "Live TV channels from LTV, a Latvian public, state-owned broadcaster.",
      "urls": [
        "ltv.lsm.lv",
        "replay.lsm.lv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Latvia",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "LTV / LSM",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "mangomolo",
      "description": "OTT video platform owned by Alpha Technology Group",
      "urls": [
        "player.mangomolo.com",
        "media.gov.kw"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Mangomolo",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "mdstrm",
      "description": "CDN hosting live content for various websites in the Americas.",
      "urls": [
        "mdstrm.com",
        "latina.pe/tvenvivo",
        "saltillo.multimedios.com/video"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "MDSTRM",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "mediaklikk",
      "description": "Live TV channels from MTVA, a Hungarian public, state-owned broadcaster.",
      "urls": [
        "mediaklikk.hu",
        "m4sport.hu",
        "hirado.hu"
      ],
      "types": [
        "live"
      ],
      "region": "Hungary",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "MédiaKlikk",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "mediavitrina",
      "description": "Russian live streaming platform hosting various Russian live TV channels.",
      "urls": [
        "mediavitrina.ru"
      ],
      "types": [
        "live"
      ],
      "region": "Russia",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "MediaVitrina",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "mixcloud",
      "description": "British music live-streaming platform for radio shows and DJ mixes.",
      "urls": [
        "mixcloud.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "Mixcloud",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "mjunoon",
      "description": "Pakistani live TV channels and video on-demand service. OTT service from mjunoon.",
      "urls": [
        "mjunoon.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Pakistan",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "author",
        "category",
        "title"
      ],
      "name": "Mjunoon",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "mrtmk",
      "description": "Live TV channels and video on-demand service from MRT, a North Macedonian public, state-owned broadcaster.",
      "urls": [
        "play.mrt.com.mk"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "North Macedonia",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "MRT MK",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "n13tv",
      "description": "Israeli live TV channel and video on-demand service owned by Network 13.",
      "urls": [
        "13tv.co.il"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Israel",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "N13 TV",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "nasaplus",
      "description": "Live and on-demand streaming platform run by NASA",
      "urls": [
        "plus.nasa.gov"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "NASA+",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "nicolive",
      "description": "Japanese live-streaming and video hosting social platform.",
      "urls": [
        "live.nicovideo.jp"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": "Required by some streams",
      "browser": null,
      "notes": [
        "Timeshift is supported"
      ],
      "arguments": [
        "--niconico-email",
        "--niconico-password",
        "--niconico-user-session",
        "--niconico-purge-credentials",
        "--niconico-timeshift-offset"
      ],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "Nico Live",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "nimotv",
      "description": "Chinese, global live-streaming platform run by Huya Live.",
      "urls": [
        "nimo.tv"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "author",
        "category",
        "title"
      ],
      "name": "Nimo TV",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "nos",
      "description": "Live TV channels and video on-demand service from NOS, a Dutch public, state-owned broadcaster.",
      "urls": [
        "nos.nl"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Netherlands",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "NOS",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "nowtvtr",
      "description": "Turkish live TV channel owned by Disney.",
      "urls": [
        "nowtv.com.tr"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "NOW TV TR",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "nrk",
      "description": "Live TV channels and video on-demand service from NRK, a Norwegian public, state-owned broadcaster.",
      "urls": [
        "tv.nrk.no",
        "radio.nrk.no"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Norway",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "NRK",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "okru",
      "description": "Russian live-streaming and video hosting social platform.",
      "urls": [
        "ok.ru",
        "mobile.ok.ru"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "OK.ru",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "olympicchannel",
      "description": "Live TV channel and video on-demand service run by the International Olympic Committee.",
      "urls": [
        "olympicchannel.com",
        "olympics.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [
        "Only non-premium content is available"
      ],
      "arguments": [],
      "metadata": [],
      "name": "Olympic Channel",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "oneplusone",
      "description": "Ukrainian live TV channels from 1 + 1 Media group, including 1 + 1, 2 + 2, PLUSPLUS, TET and UNIAN.",
      "urls": [
        "1plus1.video"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "1+1",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "onetv",
      "description": "A state/privately owned Russian live TV channel.",
      "urls": [
        "1tv.ru"
      ],
      "types": [
        "live"
      ],
      "region": "Russia",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "One TV",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "openrectv",
      "description": "Japanese live-streaming and video hosting social platform.",
      "urls": [
        "openrec.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--openrectv-email",
        "--openrectv-password"
      ],
      "metadata": [],
      "name": "OpenREC.tv",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "pandalive",
      "description": "South Korean live-streaming platform for individual live streams.",
      "urls": [
        "pandalive.co.kr"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "author",
        "title"
      ],
      "name": "PandaLive",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "piaulizaportal",
      "description": "Japanese live-streaming and video hosting platform owned by PIA Corporation.",
      "urls": [
        "ulizaportal.jp"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": "Purchased tickets are required.",
      "browser": null,
      "notes": [
        "Tickets purchased at \"PIA LIVE STREAM\" are used for this platform."
      ],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "PIA LIVE STREAM",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "picarto",
      "description": "Global live-streaming and video hosting platform for the creative community.",
      "urls": [
        "picarto.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "author",
        "category",
        "title"
      ],
      "name": "Picarto",
      "curatedPreset": "picarto",
      "accent": "#1DA1F2",
      "v": 1
    },
    {
      "id": "pixiv",
      "description": "Global live-streaming platform for the creative community.",
      "urls": [
        "sketch.pixiv.net"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--pixiv-sessionid",
        "--pixiv-devicetoken",
        "--pixiv-purge-credentials",
        "--pixiv-performer"
      ],
      "metadata": [],
      "name": "Pixiv",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "pluto",
      "description": "Live TV and video on-demand service owned by Paramount Streaming.",
      "urls": [
        "pluto.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "Pluto TV",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "pluzz",
      "description": "Live TV channels and video on-demand service from france.tv, a French public, state-owned broadcaster.",
      "urls": [
        "france.tv",
        "francetvinfo.fr"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "France, Andorra, Monaco",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "Pluzz",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "radiko",
      "description": "Japanese live radio simulcasts and time-shifted broadcasts for over 100 stations.",
      "urls": [
        "radiko.jp"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Japan",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Radiko",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "raiplay",
      "description": "Live TV channels from RAI, an Italian public, state-owned broadcaster.",
      "urls": [
        "raiplay.it"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Italy",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--raiplay-email",
        "--raiplay-password",
        "--raiplay-purge-credentials"
      ],
      "metadata": [],
      "name": "RaiPlay",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "reuters",
      "description": "Global business, financial, national and international news.",
      "urls": [
        "reuters.com",
        "reuters.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Reuters",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "rtpa",
      "description": "Live TV channels and video on-demand service from RTPA, a Spanish public broadcaster.",
      "urls": [
        "rtpa.es"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "RTPA",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "rtpplay",
      "description": "Live TV channels and video on-demand service from RTP, a Portuguese public, state-owned broadcaster.",
      "urls": [
        "rtp.pt/play"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Portugal",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "RTP Play",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "rtve",
      "description": "Live TV channels and video on-demand service from RTVE, a Spanish public, state-owned broadcaster.",
      "urls": [
        "rtve.es"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Spain",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id"
      ],
      "name": "RTVE",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "rtvs",
      "description": "Live TV channels from RTVS, a Slovak public, state-owned broadcaster.",
      "urls": [
        "rtvs.sk"
      ],
      "types": [
        "live"
      ],
      "region": "Slovakia",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "RTVS",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "ruv",
      "description": "Live TV channels and video on-demand service from RUV, an Icelandic public, state-owned broadcaster.",
      "urls": [
        "ruv.is"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Iceland",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "RÚV",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "sbscokr",
      "description": "Live TV channels from SBS, a South Korean public broadcaster.",
      "urls": [
        "www.sbs.co.kr/live"
      ],
      "types": [
        "live"
      ],
      "region": "South Korea",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "SBS",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "showroom",
      "description": "Japanese live-streaming service used primarily by Japanese idols & voice actors and their fans.",
      "urls": [
        "showroom-live.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "SHOWROOM",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "soop",
      "description": "TV and live video game broadcasts, artist performances and personal daily-life video blogs & shows.",
      "urls": [
        "play.sooplive.com",
        "play.sooplive.co.kr",
        "play.afreecatv.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--soop-username",
        "--soop-password",
        "--soop-purge-credentials",
        "--soop-stream-password"
      ],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "SOOP",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "sportal",
      "description": "Sporting channel live stream owned by Sportal, a Bulgarian sports media website.",
      "urls": [
        "sportal.bg"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Sportal",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "sportschau",
      "description": "German sports magazine live streams and VOD content, owned by ARD.",
      "urls": [
        "sportschau.de"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "Sportschau",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "ssh101",
      "description": "Global live-streaming platform.",
      "urls": [
        "ssh101.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "SSH101",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "stadium",
      "description": "Sporting live stream and video content, owned by Silver Chalice and Sinclair Broadcast Group.",
      "urls": [
        "watchstadium.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Stadium",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "steam",
      "description": "Live streaming video game broadcasts from the Steam gaming community.",
      "urls": [
        "steamcommunity.com",
        "steam.tv"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": "Some streams require a login",
      "browser": null,
      "notes": [],
      "arguments": [
        "--steam-email",
        "--steam-password"
      ],
      "metadata": [],
      "name": "Steam Community",
      "curatedPreset": "steam",
      "accent": "#4B6A8F",
      "v": 1
    },
    {
      "id": "streann",
      "description": "Global live-streaming and video on-demand hosting platform.",
      "urls": [
        "ott.streann.com",
        "centroecuador.ec",
        "columnaestilos.com",
        "evtv.online/noticias-de-venezuela",
        "telecuracao.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--streann-url"
      ],
      "metadata": [
        "title"
      ],
      "name": "Streann",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "stv",
      "description": "Live TV channels from STV, a Scottish free-to-air broadcaster.",
      "urls": [
        "player.stv.tv"
      ],
      "types": [
        "live"
      ],
      "region": "United Kingdom",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "STV",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "svtplay",
      "description": "Live TV channels and video on-demand service from SVT, a Swedish public, state-owned broadcaster.",
      "urls": [
        "svtplay.se"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Sweden",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "author",
        "category",
        "title"
      ],
      "name": "SVT Play",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "swisstxt",
      "description": "Live TV channels from RSI and SRF, operations of SRG SSR, a Swiss public broadcaster.",
      "urls": [
        "srf.ch",
        "rsi.ch"
      ],
      "types": [
        "live"
      ],
      "region": "Switzerland",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "SWISStxt",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "telefe",
      "description": "Video content from Telefe, an Argentine TV station.",
      "urls": [
        "mitelefe.com"
      ],
      "types": [
        "live"
      ],
      "region": "Argentina",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "Telefe",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "telemadrid",
      "description": "Spanish live TV channel for Telemadrid, a public regional television station.",
      "urls": [
        "telemadrid.es"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Spain",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Telemadrid",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "tf1",
      "description": "French live TV channels from TF1 Group, including LCI and TF1.",
      "urls": [
        "tf1.fr",
        "tf1info.fr",
        "lci.fr"
      ],
      "types": [
        "live"
      ],
      "region": "France",
      "account": "Required on tf1.fr",
      "browser": null,
      "notes": [],
      "arguments": [
        "--tf1-email",
        "--tf1-password",
        "--tf1-purge-credentials"
      ],
      "metadata": [],
      "name": "TF1",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "tiktok",
      "description": "TikTok is a short-form video hosting service owned by ByteDance.",
      "urls": [
        "www.tiktok.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "TikTok",
      "curatedPreset": "tiktok",
      "accent": "#EE1D52",
      "v": 1
    },
    {
      "id": "turkuvaz",
      "description": "Turkish live TV channels from Turkuvaz Media Group, including Ahaber, ATV, Minika COCUK and MinikaGO.",
      "urls": [
        "a2tv.com.tr",
        "ahaber.com.tr",
        "anews.com.tr",
        "apara.com.tr",
        "aspor.com.tr",
        "atv.com.tr",
        "atvavrupa.tv",
        "minikacocuk.com.tr",
        "minikago.com.tr",
        "vavtv.com.tr"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "various",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "Turkuvaz",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "tv360",
      "description": "A privately owned Turkish live TV channel.",
      "urls": [
        "tv360.com.tr"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TV360",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "tv3cat",
      "description": "Live TV channels and video on-demand service from CCMA, a Catalan public, state-owned broadcaster.",
      "urls": [
        "3cat.cat",
        "ccma.cat"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Spain",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TV3CAT",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "tv5monde",
      "description": "Live TV channel and video on-demand service from TV5Monde, a French free-to-air broadcaster.",
      "urls": [
        "tv5monde.com",
        "tivi5mondeplus.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "France, Belgium, Switzerland, Africa",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TV5Monde",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "tv8",
      "description": "Turkish live TV channel owned by Acun Medya Group.",
      "urls": [
        "tv8.com.tr"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TV8",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "tv999",
      "description": "Turkish live TV channel owned by Detelina Media.",
      "urls": [
        "tv999.bg"
      ],
      "types": [
        "live"
      ],
      "region": "Bulgaria",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TV999",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "tvazteca",
      "description": "Live TV channels and video on-demand service from TV Azteca, a Mexican free-to-air broadcaster.",
      "urls": [
        "tvazteca.com",
        "adn40.mx"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Mexico",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TV Azteca",
      "curatedPreset": null,
      "accent": "#2ED573",
      "v": 1
    },
    {
      "id": "tvibo",
      "description": "Global live streaming and video hosting platform.",
      "urls": [
        "player.tvibo.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TVibo",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "tviplayer",
      "description": "Live TV channels and video on-demand service from TVI, a Portuguese free-to-air broadcaster.",
      "urls": [
        "tviplayer.iol.pt"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TVI Player",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "tvp",
      "description": "Live TV channels and VODs from TVP, a Polish public, state-owned broadcaster.",
      "urls": [
        "vod.tvp.pl",
        "tvp.info",
        "sport.tvp.pl"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Poland",
      "account": null,
      "browser": null,
      "notes": [
        "Some live streams and VODs may be geo-restricted. Authentication is not supported."
      ],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "TVP",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "tvtoya",
      "description": "Polish live TV channel owned by Toya.",
      "urls": [
        "tvtoya.pl"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "TV Toya",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    },
    {
      "id": "twitcasting",
      "description": "Global live broadcasting and live broadcast archiving social platform.",
      "urls": [
        "twitcasting.tv"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--twitcasting-password"
      ],
      "metadata": [
        "id"
      ],
      "name": "TwitCasting",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "twitch",
      "description": "Global live-streaming and video hosting social platform owned by Amazon.",
      "urls": [
        "twitch.tv"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": "Required for getting a new client-integrity token.",
      "notes": [
        "See the Authentication docs on how to prevent ads.",
        "Read more about embedded ads here.",
        "Higher quality streams are supported.",
        "Low latency streaming is supported.",
        "Acquires a client-integrity token on streaming access token failure."
      ],
      "arguments": [
        "--twitch-low-latency",
        "--twitch-supported-codecs",
        "--twitch-api-header",
        "--twitch-access-token-param",
        "--twitch-force-client-integrity",
        "--twitch-purge-client-integrity"
      ],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "Twitch",
      "curatedPreset": "twitch",
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "ustreamtv",
      "description": "Global live-streaming and video on-demand platform owned by IBM.",
      "urls": [
        "ustream.tv",
        "video.ibm.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--ustream-password"
      ],
      "metadata": [],
      "name": "Ustream",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "ustvnow",
      "description": "US live TV channels. OTT service from USTVnow.",
      "urls": [
        "ustvnow.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": "Required, additional subscription required by some streams",
      "browser": null,
      "notes": [],
      "arguments": [
        "--ustvnow-username",
        "--ustvnow-password"
      ],
      "metadata": [],
      "name": "USTVNow",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "vidio",
      "description": "Indonesian & international live TV channels and video on-demand service. OTT service from Vidio.",
      "urls": [
        "vidio.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id"
      ],
      "name": "Vidio",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "vimeo",
      "description": "Global live-streaming and video hosting social platform.",
      "urls": [
        "vimeo.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [
        "Password protected streams are not supported"
      ],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "Vimeo",
      "curatedPreset": "vimeo",
      "accent": "#1AB7EA",
      "v": 1
    },
    {
      "id": "vinhlongtv",
      "description": "Vietnamese live TV channels from THVL, including THVL1, THVL2, THVL3 and THVL4.",
      "urls": [
        "thvli.vn"
      ],
      "types": [
        "live"
      ],
      "region": "Vietnam",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "Vĩnh Long TV",
      "curatedPreset": null,
      "accent": "#FFD700",
      "v": 1
    },
    {
      "id": "vk",
      "description": "Russian live-streaming and video hosting social platform.",
      "urls": [
        "vk.com",
        "vk.ru"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "title"
      ],
      "name": "VK",
      "curatedPreset": "vk",
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "vkvideolive",
      "description": "Russian live-streaming platform for gaming and esports, owned by VKontakte. Formerly called vkplay.",
      "urls": [
        "live.vkvideo.ru",
        "live.vkplay.ru",
        "vkplay.live"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "VK Video Live",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "welt",
      "description": "German news and documentaries TV channel, owned by Axel Springer SE.",
      "urls": [
        "welt.de"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Germany",
      "account": null,
      "browser": null,
      "notes": [
        "Some VODs are mp4 which may not stream, use -o to download"
      ],
      "arguments": [],
      "metadata": [
        "title"
      ],
      "name": "WELT",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "wwenetwork",
      "description": "Live and on-demand video service from World Wrestling Entertainment, Inc.",
      "urls": [
        "network.wwe.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": "Required",
      "browser": null,
      "notes": [],
      "arguments": [
        "--wwenetwork-email",
        "--wwenetwork-password"
      ],
      "metadata": [
        "id",
        "title"
      ],
      "name": "WWE Network",
      "curatedPreset": null,
      "accent": "#9146FF",
      "v": 1
    },
    {
      "id": "youtube",
      "description": "Global live-streaming and video hosting social platform owned by Google.",
      "urls": [
        "youtube.com",
        "youtu.be"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [
        "VOD content and protected videos are not supported"
      ],
      "arguments": [],
      "metadata": [
        "id",
        "author",
        "category",
        "title"
      ],
      "name": "YouTube",
      "curatedPreset": "youtube",
      "accent": "#FF0000",
      "v": 1
    },
    {
      "id": "youtvua",
      "description": "Ukrainian OTT TV service owned by TOV Platforma TV.",
      "urls": [
        "youtv.ua"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "YouTV",
      "curatedPreset": null,
      "accent": "#00D7FF",
      "v": 1
    },
    {
      "id": "yupptv",
      "description": "Indian live TV channels and video on-demand service. OTT service from YuppTV.",
      "urls": [
        "yupptv.com"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": "Some streams require an account and subscription",
      "browser": null,
      "notes": [],
      "arguments": [
        "--yupptv-boxid",
        "--yupptv-yuppflixtoken",
        "--yupptv-purge-credentials"
      ],
      "metadata": [],
      "name": "YuppTV",
      "curatedPreset": null,
      "accent": "#4680C2",
      "v": 1
    },
    {
      "id": "zattoo",
      "description": "European live TV channels and video on-demand service. OTT service from Zattoo.",
      "urls": [
        "zattoo.com",
        "iptv.glattvision.ch",
        "www.saktv.ch",
        "www.vtxtv.ch",
        "mobiltv.quickline.com",
        "www.quantum-tv.com",
        "tvonline.ewe.de",
        "nettv.netcologne.de",
        "tvplus.m-net.de",
        "player.waly.tv",
        "www.1und1.tv",
        "www.netplus.tv",
        "www.bbv-tv.net",
        "www.meinewelt.cc"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [
        "--zattoo-email",
        "--zattoo-password",
        "--zattoo-purge-credentials",
        "--zattoo-stream-types"
      ],
      "metadata": [],
      "name": "Zattoo",
      "curatedPreset": null,
      "accent": "#B18CFF",
      "v": 1
    },
    {
      "id": "zdf_mediathek",
      "description": "Live TV channels and video on-demand service from ZDF, a German public, independent broadcaster.",
      "urls": [
        "zdf.de"
      ],
      "types": [
        "live",
        "vod"
      ],
      "region": "Germany",
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [
        "id",
        "title"
      ],
      "name": "ZDF Mediathek",
      "curatedPreset": null,
      "accent": "#FB7299",
      "v": 1
    },
    {
      "id": "zeenews",
      "description": "Indian Hindi-language news channel covering world & Indian news, business, entertainment and sport.",
      "urls": [
        "zeenews.india.com"
      ],
      "types": [
        "live"
      ],
      "region": null,
      "account": null,
      "browser": null,
      "notes": [],
      "arguments": [],
      "metadata": [],
      "name": "Zee News",
      "curatedPreset": null,
      "accent": "#FF7F00",
      "v": 1
    }
  ],
  "curatedPresetPluginIds": [
    "twitch",
    "youtube",
    "tiktok",
    "kick",
    "facebook",
    "bigo",
    "dailymotion",
    "vimeo",
    "steam",
    "bilibili",
    "huya",
    "picarto",
    "vk",
    "dlive",
    "goodgame",
    "abematv",
    "aloula"
  ],
  "presetsNotInBuiltins": [
    "instagram",
    "trovo",
    "youtu-be",
    "custom"
  ]
};
