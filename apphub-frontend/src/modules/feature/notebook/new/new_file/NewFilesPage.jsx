import LocalizationHandler from "common/js/LocalizationHandler";
import localizationData from "./new_file_localization.json";
import "./new_file.css";
import { useParams } from "react-router";
import { useEffect, useState } from "react";
import NotificationService from "common/js/notification/NotificationService";
import Stream from "common/js/collection/Stream";
import FileGroup from "./group/FileGroup";
import FileGroupData from "./group/FileGroupData";
import create from "./NewFileSaver";
import Header from "common/component/Header";
import ParentSelector from "../../common/parent_selector/ParentSelector";
import Button from "common/component/input/Button";
import Footer from "common/component/Footer";
import { addAndSet } from "common/js/Utils";
import { ToastContainer } from "react-toastify";
import Spinner from "common/component/Spinner";
import { NOTEBOOK_NEW_PAGE, NOTEBOOK_PAGE } from "../../NotebookEndpoints";

const NewFilesPage = () => {
    const localizationHandler = new LocalizationHandler(localizationData);
    document.title = localizationHandler.get("title");

    const { parent } = useParams();
    const [parentId, setParentId] = useState(parent === "null" ? null : parent);
    const [fileGroups, setFileGroups] = useState([new FileGroupData()]);
    const [spinnerCount, setSpinnerCount] = useState(0);
    const handleDisplaySpinner = (show) => {
        if (show) {
            setSpinnerCount(c => c + 1);
        } else {
            setSpinnerCount(c => Math.max(0, c - 1));
        }
    };

    useEffect(() => NotificationService.displayStoredMessages(), []);

    const getFileGroups = () => {
        return new Stream(fileGroups)
            .map(fileGroup => <FileGroup
                key={fileGroup.id}
                fileGroup={fileGroup}
                fileGroups={fileGroups}
                setFileGroups={setFileGroups}
            />)
            .toList();
    }

    const uploadFiles = async () => {
        const files = new Stream(fileGroups)
            .flatMap(fileGroup => new Stream(fileGroup.files))
            .toList();

        let allUploadSuccessful = true;
        for (let i = 0; i < files.length; i++) {
            if (!await uploadFile(files[i])) {
                allUploadSuccessful = false;
            }
        }

        if (allUploadSuccessful === true) {
            window.location.href = NOTEBOOK_PAGE;
        } else {
            NotificationService.showError(localizationHandler.get("file-upload-failed"));
        }
    }

    const uploadFile = async (file) => {
            return await create(file.fileName, file, parentId, handleDisplaySpinner);
    }

    return (
        <div id="notebook-new-file" className="main-page">
            <Header label={localizationHandler.get("page-title")} />

            <main id="notebook-new-file-main">
                <ParentSelector
                    parentId={parentId}
                    setParentId={setParentId}
                                    setDisplaySpinner={handleDisplaySpinner}
                />

                <div id="notebook-new-files-content-wrapper">
                    {getFileGroups()}
                </div>
            </main>

            <Footer
                leftButtons={[
                    <Button
                        key="add-group"
                        id="notebook-new-files"
                        label={localizationHandler.get("add-group")}
                        onclick={() => addAndSet(fileGroups, new FileGroupData(), setFileGroups)}
                    />
                ]}

                rightButtons={[
                    <Button
                        key="back-button"
                        id="notebook-new-file-back-button"
                        label={localizationHandler.get("back")}
                        onclick={() => window.location.href = NOTEBOOK_NEW_PAGE.assembleUrl({ parent: parent })}
                    />,
                    <Button
                        key="home-button"
                        id="notebook-new-file-home-button"
                        label={localizationHandler.get("home")}
                        onclick={() => window.location.href = NOTEBOOK_PAGE}
                    />
                ]}

                centerButtons={[
                    <Button
                        key="create-button"
                        id="notebook-new-file-create-button"
                        label={localizationHandler.get("create")}
                        onclick={() => uploadFiles()}
                    />
                ]}
            />

            <ToastContainer />

            {spinnerCount > 0 && <Spinner />}
        </div>
    );
}

export default NewFilesPage;