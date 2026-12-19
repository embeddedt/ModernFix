#!/usr/bin/python3

import argparse, json, os

parser = argparse.ArgumentParser(description='Generate ModernFix patch summary Markdown file from a built version.')
parser.add_argument('-n', '--name', required=True, help='Stonecutter version to document; its resources must be built (processResources)')

args = parser.parse_args()

resources = os.path.join('versions', args.name, 'build', 'resources', 'main')
with open(os.path.join(resources, 'modernfix', 'options.json')) as f:
    options = json.load(f)
with open(os.path.join(resources, 'assets', 'modernfix', 'lang', 'en_us.json')) as f:
    lang = json.load(f)

with open('doc/generated/' + args.name + '-Summary-of-Patches.md', 'w') as output_file:
    print(file=output_file)
    for option in sorted(options):
        print(f"### `{option}`", file=output_file)
        print(file=output_file)
        print(lang["modernfix.option." + option], file=output_file)
        print(file=output_file)
