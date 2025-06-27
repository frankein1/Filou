# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

from deepdiff import DeepDiff
from deepdiff import DeepSearch

def get_diff(t1,t2,ignore_order=False, exact_match=True):
    excludedRegex = [r"root\[.+\]\[.+\]\['TAD_NUM_ADS'\]", r"root\[.+\]\[.+\]\['TECV2_LIB_MAPPING'\]",  r"root\['timestamp'\]"]
    if  exact_match == True:
        ddiff = DeepDiff(t1, t2, exclude_regex_paths=excludedRegex, ignore_type_in_groups=[(None, str, int)], verbose_level=2, ignore_order=ignore_order)
        ddiff.to_dict()
        status = 'FAILED' if ddiff else 'PASSED'
    else:
        if isinstance(t1, list):
            for dict_to_check in t1:
                print(f'Ok for dict : {dict_to_check}')
                ddiff = DeepSearch(t2, dict_to_check, verbose_level=2) 
                if not ddiff: break
        else:
            ddiff = DeepSearch(t2, t1, verbose_level=2)
        status = 'PASSED' if ddiff else 'FAILED'
    return  ddiff, status 



