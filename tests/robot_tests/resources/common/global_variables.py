# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

ENVIRONNEMENT = {
    "Local" : {
        "URL" : "http://localhost:4200",
    },
}

BROWSER_MODE = {
    "Normal_Mode" : {
    	"width" : "1920",
	"height" : "1080",    # Mode Normal : enable_presenter_mode doit etre a False
    },
    "Pres_Mode" : {
    	"width" : "1580",    #1580
	"height" : "920",    #920, Mode Presentation : enable_presenter_mode doit etre a Presenter_Mode
    },
}

RECORD_MODE = {
    "dir": "videos",
    "size" : {
	"width" : "1920",
        "height" : "1080",
    },
}



POSTENDPOINT = {
    "ENDPOINT":{
        "csv-zip": "/api/v1/csv-data/import",
        "suprimer_depot": "api/v1/test/user/delete-all-by-department?department=88",
    },
}
