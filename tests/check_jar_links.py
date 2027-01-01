"""Check that every BridgeTap method and field used inside a JAR exists in that same JAR."""
import struct
import sys
import zipfile

PREFIX = "com/bridger/"


def parse(data):
    count, at, pool = struct.unpack(">H", data[8:10])[0], 10, {}
    index = 1
    while index < count:
        tag = data[at]
        if tag == 1:
            size = struct.unpack(">H", data[at + 1:at + 3])[0]
            pool[index] = data[at + 3:at + 3 + size].decode("utf-8", "replace")
            at += 3 + size
        elif tag in (7, 8, 16, 19, 20):
            pool[index] = (tag,) + struct.unpack(">H", data[at + 1:at + 3])
            at += 3
        elif tag == 15:
            at += 4
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            pool[index] = (tag,) + struct.unpack(">HH", data[at + 1:at + 5])
            at += 5
        elif tag in (5, 6):
            at += 9
            index += 1
        else:
            raise ValueError(f"Unknown constant {tag}")
        index += 1
    name = lambda i: pool[pool[i][1]]
    _, this, parent, interfaces = struct.unpack(">HHHH", data[at:at + 8])
    at += 8
    parents = ([name(parent)] if parent else []) + [name(i) for i in struct.unpack(f">{interfaces}H", data[at:at + 2 * interfaces])]
    at += 2 * interfaces
    members = set()
    for _ in range(2):
        amount = struct.unpack(">H", data[at:at + 2])[0]
        at += 2
        for _ in range(amount):
            _, label, kind, attributes = struct.unpack(">HHHH", data[at:at + 8])
            at += 8
            members.add((pool[label], pool[kind]))
            for _ in range(attributes):
                at += 6 + struct.unpack(">I", data[at + 2:at + 6])[0]
    used = set()
    for value in pool.values():
        if isinstance(value, tuple) and value[0] in (9, 10, 11):
            pair = pool[value[2]]
            used.add((name(value[1]), pool[pair[1]], pool[pair[2]]))
    types = {pool[v[1]] for v in pool.values() if isinstance(v, tuple) and v[0] == 7}
    return name(this), parents, members, used, types


def main(path):
    with zipfile.ZipFile(path) as jar:
        classes = {}
        for item in jar.namelist():
            if item.endswith(".class"):
                this, *rest = parse(jar.read(item))
                classes[this] = rest

    def missing(owner, member):
        """True only when the whole hierarchy is inside the JAR and none declares the member."""
        if owner not in classes:
            return owner.startswith(PREFIX)
        parents, members = classes[owner][:2]
        if member in members:
            return False
        return all(p == "java/lang/Object" or missing(p, member) for p in parents)

    errors = set()
    for source, (_, _, used, types) in classes.items():
        for owner, label, kind in used:
            if owner.startswith(PREFIX) and missing(owner, (label, kind)):
                errors.add(f"{source} -> {owner}.{label}{kind}")
        for kind in types:
            kind = kind.lstrip("[")
            kind = kind[1:-1] if kind.startswith("L") and kind.endswith(";") else kind
            if kind.startswith(PREFIX) and kind not in classes:
                errors.add(f"{source} -> missing class {kind}")
    if errors:
        raise SystemExit("Broken links:\n" + "\n".join(sorted(errors)))
    print(f"PASS: BridgeTap links resolved in {len(classes)} classes")


if __name__ == "__main__":
    main(sys.argv[1])
