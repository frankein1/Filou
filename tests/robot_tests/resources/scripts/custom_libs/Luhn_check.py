# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

from random import randint

def generate_valide_SIREN():
    length = 9
    chars = '0123456789'
    maxi = len(chars) - 1
    counter = 1
    while counter < 50:
        siren = ''.join(chars[randint(0, maxi)] for _ in range(length))
        print (siren)
        is_valid = check_luhn(siren)
        if is_valid: break
        counter += 1
    print(f"SIREN valide = {siren}")
    return  siren

def generate_valide_SIRET():
    siren = generate_valide_SIREN()
    length = 5
    chars = '0123456789'
    maxi = len(chars) - 1
    counter = 1
    while counter < 50:
        nic = ''.join(chars[randint(0, maxi)] for _ in range(length))
        siret = siren + nic
        print (nic)
        is_valid = check_luhn(siret)
        if is_valid: break
        counter += 1
    print(f"SIRET valide = {siret}")
    return  siren, nic

def check_luhn(number):
     
    nDigits = len(number)
    nSum = 0
    isSecond = False
     
    for i in range(nDigits - 1, -1, -1):
        d = ord(number[i]) - ord('0')
        if (isSecond == True):
            d = d * 2
        # We add two digits to handle
        # cases that make two digits after
        # doubling
        nSum += d // 10
        nSum += d % 10
        isSecond = not isSecond
     
    if (nSum % 10 == 0):
        return True
    else:
        return False

# siren, nic = generate_valide_SIRET()
# print(siren)
# print(nic)