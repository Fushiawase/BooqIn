from functools import *

def processLine(line:str):
    if (len(line) <= 2 or line.find("Content") != -1 or line.find("TopAB") != -1):
        return ""
    
    newLine = line.replace(",", " ").replace("\n", " ").split(" ")
    if (len(newLine) < 2):
        return ""
    return newLine[0] + " " + newLine[1]

def add(str1, str2):
    if (str2 == ""):
        return str1
    return str1 + "\n" + str2

file = open("./authorsDirt.txt", "r", encoding="UTF-8")

lines = file.readlines()

lines = [processLine(line) for line in lines]

file = open("./authorsClean.txt", "w",encoding="UTF-8")



file.write(reduce(add, lines, ""))
